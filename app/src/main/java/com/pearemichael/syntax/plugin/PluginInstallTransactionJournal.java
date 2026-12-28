package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.*;
import java.nio.channels.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Durable review/install journal. Installed packages remain disabled; no method executes plugin code or grants capabilities. */
public final class PluginInstallTransactionJournal {
 public enum State { STAGED, PREFLIGHTED, CONSENTED, ADMISSION_REVIEW_PENDING, INSTALLED_DISABLED, ROLLBACK_PENDING, ROLLED_BACK }
 public static final class Binding {
  public final String stagingId,sha256,pluginId,publisherId,version,hostApiVersion,catalogueVersion;
  public final long sizeBytes; public final List<String> requestedCapabilities;
  public Binding(String sid,String hash,long size,String plugin,String publisher,String ver,String api,String catalog,List<String> caps){
   if(sid==null||!sid.matches("[a-f0-9-]{36}\\.zip")||hash==null||!hash.matches("[a-f0-9]{64}")||size<=0||size>PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES||!identity(plugin)||!identity(publisher)||!version(ver)||!version(api)||!version(catalog)||caps==null||caps.size()>32)throw new IllegalArgumentException("Invalid transaction binding");
   List<String> copy=new ArrayList<>(); for(String c:caps){if(c==null||!c.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*)+@[0-9]+")||copy.contains(c))throw new IllegalArgumentException("Invalid transaction capability");copy.add(c);} Collections.sort(copy);
   stagingId=sid;sha256=hash;sizeBytes=size;pluginId=plugin;publisherId=publisher;version=ver;hostApiVersion=api;catalogueVersion=catalog;requestedCapabilities=Collections.unmodifiableList(copy);
  }
 }
 public static final class Transaction {
  public final String id; public final Binding binding; public final State state; public final long updatedAt;
  private Transaction(String id,Binding b,State s,long t){this.id=id;binding=b;state=s;updatedAt=t;}
 }
 private interface Io<T>{T run()throws IOException;}
 private static final Object JVM_LOCK=new Object(); private static final String PREFIX="syntax-install-transaction-",LOCK=".syntax-install-transaction.lock"; private static final int MAX_TRANSACTIONS=512,MAX_DIRECTORY_ENTRIES=1024; private final File dir;
 public PluginInstallTransactionJournal(File privateDir){if(privateDir==null)throw new IllegalArgumentException("directory required");dir=privateDir;}
 public Transaction create(Binding b)throws IOException{
  if(b==null)throw new IllegalArgumentException("binding required");
  synchronized(JVM_LOCK){return locked(()->{
   File[] entries=dir.listFiles();
   if(entries==null)throw new IOException("Cannot enumerate transaction journal");
   if(entries.length>MAX_DIRECTORY_ENTRIES)throw new IOException("Transaction journal directory entry limit exceeded");
   int records=0;
   Set<String> existingStagingIds=new HashSet<>();
   boolean activePackageIdentityExists=false;
   for(File entry:entries){
    String name=entry.getName();
    if(!name.startsWith(PREFIX)||!name.endsWith(".json"))continue;
    if(++records>=MAX_TRANSACTIONS)throw new IOException("Transaction journal record limit reached");
    String existingId=name.substring(PREFIX.length(),name.length()-5);
    if(!existingId.matches("[a-f0-9-]{36}"))
     throw new IOException("Invalid transaction journal filename");
    Transaction existing=read(existingId);
    if(!existingStagingIds.add(existing.binding.stagingId))
     throw new IOException("Multiple transactions reference one staged package");
    if(existing.binding.stagingId.equals(b.stagingId))
     throw new IOException("Staged package already has a transaction journal");
    if(existing.state!=State.ROLLED_BACK
      && existing.binding.pluginId.equals(b.pluginId)
      && existing.binding.publisherId.equals(b.publisherId)
      && existing.binding.version.equals(b.version)
      && existing.binding.sha256.equals(b.sha256)
      && existing.binding.sizeBytes==b.sizeBytes)
     activePackageIdentityExists=true;
   }
   if(activePackageIdentityExists)
    throw new IOException("An active transaction already exists for this exact package identity");
   String id=UUID.randomUUID().toString();
   Transaction t=new Transaction(id,b,State.STAGED,System.currentTimeMillis());
   write(t);
   return t;
  });}
 }
 public Transaction get(String id)throws IOException{validId(id);synchronized(JVM_LOCK){return locked(()->read(id));}}

 /** Finds the unique durable transaction bound to one staged package after process restart. */
 public Transaction findByStagingId(String stagingId)throws IOException{
  if(stagingId==null||!stagingId.matches("[a-f0-9-]{36}\\.zip"))
   throw new IOException("Invalid staged package identifier");
  synchronized(JVM_LOCK){return locked(()->{
   File[] entries=dir.listFiles();if(entries==null)throw new IOException("Cannot enumerate transaction journal");
   if(entries.length>MAX_DIRECTORY_ENTRIES)throw new IOException("Transaction journal directory entry limit exceeded");
   Transaction found=null;int records=0;
   for(File entry:entries){
    String name=entry.getName();
    if(!name.startsWith(PREFIX)||!name.endsWith(".json"))continue;
    if(++records>MAX_TRANSACTIONS)throw new IOException("Transaction journal record limit exceeded");
    String id=name.substring(PREFIX.length(),name.length()-5);
    if(!id.matches("[a-f0-9-]{36}"))throw new IOException("Invalid transaction journal filename");
    Transaction candidate=read(id);
    if(candidate.binding.stagingId.equals(stagingId)){
     if(found!=null)throw new IOException("Multiple transactions reference one staged package");
     found=candidate;
    }
   }
   return found;
  });}
 }
 /** Returns a bounded snapshot of every valid durable transaction for startup reconciliation. */
 public List<Transaction> listTransactions()throws IOException{
  synchronized(JVM_LOCK){return locked(()->{
   File[] entries=dir.listFiles();if(entries==null)throw new IOException("Cannot enumerate transaction journal");
   if(entries.length>MAX_DIRECTORY_ENTRIES)throw new IOException("Transaction journal directory entry limit exceeded");
   List<Transaction> result=new ArrayList<>();
   Set<String> stagedIds=new HashSet<>();
   Set<String> activePackageIdentities=new HashSet<>();
   for(File entry:entries){
    String name=entry.getName();
    if(!name.startsWith(PREFIX)||!name.endsWith(".json"))continue;
    if(result.size()>=MAX_TRANSACTIONS)throw new IOException("Transaction journal record limit exceeded");
    String id=name.substring(PREFIX.length(),name.length()-5);
    if(!id.matches("[a-f0-9-]{36}")||Files.isSymbolicLink(entry.toPath()))
     throw new IOException("Invalid transaction journal entry");
    Transaction transaction=read(id);
    if(!stagedIds.add(transaction.binding.stagingId))
     throw new IOException("Multiple transactions reference one staged package");
    if(transaction.state!=State.ROLLED_BACK
      && !activePackageIdentities.add(packageIdentityKey(transaction.binding)))
     throw new IOException("Multiple active transactions exist for one exact package identity");
    result.add(transaction);
   }
   return Collections.unmodifiableList(result);
  });}
 }
 public Transaction markPreflighted(String id)throws IOException{return change(id,State.STAGED,State.PREFLIGHTED);}
 public Transaction recordConsent(String id,LocalPluginInstallConsentStore store)throws IOException{
  if(store==null)throw new IllegalArgumentException("consent store required");validId(id);
  synchronized(JVM_LOCK){return locked(()->{Transaction t=read(id);if(t.state!=State.PREFLIGHTED)throw transition(t.state,State.CONSENTED);Binding b=t.binding;
   if(!store.hasConsent(b.pluginId,b.publisherId,b.version,b.sha256))throw new IOException("Exact package consent is not present");
   Transaction n=new Transaction(id,b,State.CONSENTED,System.currentTimeMillis());write(n);return n;});}
 }
 public Transaction requestAdmissionReview(String id)throws IOException{return change(id,State.CONSENTED,State.ADMISSION_REVIEW_PENDING);}
 /** Records completion only after the verified package and INSTALLED_DISABLED metadata are durable. */
 public Transaction markInstalledDisabled(String id)throws IOException{return change(id,State.ADMISSION_REVIEW_PENDING,State.INSTALLED_DISABLED);}
 public Transaction requestRollback(String id)throws IOException{
  validId(id);synchronized(JVM_LOCK){return locked(()->{Transaction t=read(id);if(t.state==State.ROLLED_BACK||t.state==State.ROLLBACK_PENDING)return t;
   if(t.state!=State.STAGED&&t.state!=State.PREFLIGHTED&&t.state!=State.CONSENTED&&t.state!=State.ADMISSION_REVIEW_PENDING)throw transition(t.state,State.ROLLBACK_PENDING);
   Transaction n=new Transaction(id,t.binding,State.ROLLBACK_PENDING,System.currentTimeMillis());write(n);return n;});}
 }
 public Transaction completeRollback(String id)throws IOException{return change(id,State.ROLLBACK_PENDING,State.ROLLED_BACK);}
 private Transaction change(String id,State from,State to)throws IOException{validId(id);synchronized(JVM_LOCK){return locked(()->{Transaction t=read(id);if(t.state!=from)throw transition(t.state,to);Transaction n=new Transaction(id,t.binding,to,System.currentTimeMillis());write(n);return n;});}}
 private static IOException transition(State a,State b){return new IOException("Invalid transaction transition: "+a+" -> "+b);}
 private Transaction read(String id)throws IOException{
  File f=file(id);
  if(Files.isSymbolicLink(f.toPath())||!Files.isRegularFile(f.toPath(),LinkOption.NOFOLLOW_LINKS))
   throw new IOException("Transaction journal unavailable or invalid");
  try(FileChannel channel=FileChannel.open(f.toPath(),StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
   ByteBuffer bytes=ByteBuffer.allocate(16385);
   while(channel.read(bytes)!=-1){
    if(bytes.position()>16384)throw new IOException("Transaction journal size limit exceeded");
   }
   if(bytes.position()==0)throw new IOException("Transaction journal is empty");
   byte[] content=Arrays.copyOf(bytes.array(),bytes.position());
   JSONObject j=new JSONObject(new String(content,StandardCharsets.UTF_8));
   if(!"SYNTAX-INSTALL-TX-1".equals(j.getString("schema"))||!id.equals(j.getString("id")))
    throw new IOException("Transaction journal identity mismatch");
   JSONObject b=j.getJSONObject("binding");JSONArray a=b.getJSONArray("requestedCapabilities");
   List<String> caps=new ArrayList<>();for(int i=0;i<a.length();i++)caps.add(a.getString(i));
   Binding binding=new Binding(b.getString("stagingId"),b.getString("sha256"),b.getLong("sizeBytes"),
    b.getString("pluginId"),b.getString("publisherId"),b.getString("version"),
    b.getString("hostApiVersion"),b.getString("catalogueVersion"),caps);
   State state=State.valueOf(j.getString("state"));long time=j.getLong("updatedAt");
   if(time<=0)throw new IOException("Transaction timestamp invalid");
   return new Transaction(id,binding,state,time);
  }catch(JSONException|IllegalArgumentException e){throw new IOException("Transaction journal corrupt",e);}
 }
 private void write(Transaction t)throws IOException{
  JSONObject b=new JSONObject(),j=new JSONObject();try{JSONArray a=new JSONArray();for(String c:t.binding.requestedCapabilities)a.put(c);
   b.put("stagingId",t.binding.stagingId);b.put("sha256",t.binding.sha256);b.put("sizeBytes",t.binding.sizeBytes);b.put("pluginId",t.binding.pluginId);b.put("publisherId",t.binding.publisherId);b.put("version",t.binding.version);b.put("hostApiVersion",t.binding.hostApiVersion);b.put("catalogueVersion",t.binding.catalogueVersion);b.put("requestedCapabilities",a);
   j.put("schema","SYNTAX-INSTALL-TX-1");j.put("id",t.id);j.put("state",t.state.name());j.put("updatedAt",t.updatedAt);j.put("binding",b);
  }catch(JSONException e){throw new IOException("Cannot encode transaction",e);}
  byte[] bytes=j.toString().getBytes(StandardCharsets.UTF_8);if(bytes.length>16384)throw new IOException("Transaction journal size limit");
  File tmp=File.createTempFile(PREFIX,".tmp",dir);try{if(!owner(tmp,false))throw new IOException("Cannot restrict transaction temp");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(bytes);out.flush();out.getFD().sync();}
   Files.move(tmp.toPath(),file(t.id).toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);if(!owner(file(t.id),false))throw new IOException("Cannot restrict transaction journal");syncDir();
  }finally{Files.deleteIfExists(tmp.toPath());}
 }
 private <T>T locked(Io<T> op)throws IOException{ensureDir();File lf=new File(dir,LOCK);if(Files.isSymbolicLink(lf.toPath()))throw new IOException("Transaction lock is a link");
  try(FileChannel ch=FileChannel.open(lf.toPath(),StandardOpenOption.CREATE,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS)){if(!owner(lf,false))throw new IOException("Cannot restrict transaction lock");ch.force(true);syncDir();try(FileLock ignored=ch.lock()){cleanupAbandonedTemporaryFiles();return op.run();}}
 }
 /** A process may die after writing a temp journal but before its atomic rename. The journal lock
  * proves no cooperating writer currently owns these files, so only validated temp entries are reclaimed. */
 private void cleanupAbandonedTemporaryFiles()throws IOException{
  File[] entries=dir.listFiles();if(entries==null)throw new IOException("Cannot enumerate transaction journal");
  if(entries.length>MAX_DIRECTORY_ENTRIES)
   throw new IOException("Transaction journal directory entry limit exceeded");
  boolean removed=false;
  for(File entry:entries){
   String name=entry.getName();
   if(!name.startsWith(PREFIX)||!name.endsWith(".tmp"))continue;
   if(Files.isSymbolicLink(entry.toPath())
      ||!Files.isRegularFile(entry.toPath(),LinkOption.NOFOLLOW_LINKS))
    throw new IOException("Invalid transaction temporary journal entry");
   if(!Files.deleteIfExists(entry.toPath()))throw new IOException("Cannot remove abandoned transaction temporary journal");
   removed=true;
  }
  if(removed)syncDir();
 }
 private void ensureDir()throws IOException{if(Files.isSymbolicLink(dir.toPath()))throw new IOException("Transaction directory is a link");if(!dir.exists()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException("Cannot create transaction directory");
  if(!Files.isDirectory(dir.toPath(),LinkOption.NOFOLLOW_LINKS)||!owner(dir,true)||!dir.getAbsoluteFile().toPath().normalize().equals(dir.getCanonicalFile().toPath()))throw new IOException("Transaction directory invalid");}
 private void syncDir()throws IOException{try(FileChannel ch=FileChannel.open(dir.toPath(),StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){ch.force(true);}catch(UnsupportedOperationException e){throw new IOException("Durable transaction directory sync unavailable",e);}}
 private File file(String id){return new File(dir,PREFIX+id+".json");}
 private static boolean owner(File f,boolean d){return f.setReadable(false,false)&&f.setWritable(false,false)&&f.setExecutable(false,false)&&f.setReadable(true,true)&&f.setWritable(true,true)&&(!d||f.setExecutable(true,true));}
 private static String packageIdentityKey(Binding binding){
  return binding.pluginId+"\\u0000"+binding.publisherId+"\\u0000"+binding.version+"\\u0000"
   +binding.sha256+"\\u0000"+binding.sizeBytes;
 }
 private static void validId(String s)throws IOException{if(s==null||!s.matches("[a-f0-9-]{36}"))throw new IOException("Invalid transaction identifier");}
 private static boolean identity(String s){return s!=null&&s.length()<=253&&s.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}");}
 private static boolean version(String s){return s!=null&&s.length()<=64&&s.matches("[A-Za-z0-9][A-Za-z0-9.+_-]*");}
}
