package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public class PluginInstallTransactionJournalTest {
 @Rule public TemporaryFolder temporary=new TemporaryFolder();
 private static final String ID="com.example.plugin",PUB="org.example.publisher",VER="1.0.0",API="1.0.0",CAT="1.0.0";
 private String hash(byte[] bytes)throws Exception{StringBuilder s=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes))s.append(String.format("%02x",b&255));return s.toString();}
 private PluginPackageStagingStore.StagedPackage stage(File dir)throws Exception{
  return stage(dir,"transaction-package");
 }
 private PluginPackageStagingStore.StagedPackage stage(File dir,String payload)throws Exception{
  byte[] bytes=payload.getBytes(StandardCharsets.UTF_8);File src=new File(dir,"source-"+java.util.UUID.randomUUID()+".zip");
  try(FileOutputStream out=new FileOutputStream(src)){out.write(bytes);}
  return new PluginPackageStagingStore(new File(dir,"staged")).stage(src,
   new PluginPackageDescriptor(ID,"org.example.plugin",VER,hash(bytes),bytes.length));
 }
 private static java.util.Map<String,String> supported(String storageVersion){java.util.Map<String,String> m=new java.util.HashMap<>();m.put("storage.private",storageVersion);m.put("ui.panel.present","1");return m;}
 private PluginInstallTransactionJournal journal(File dir){return new PluginInstallTransactionJournal(new File(dir,"transactions"));}
 private PluginInstallTransactionJournal.Binding binding(PluginPackageStagingStore.StagedPackage s){
  return new PluginInstallTransactionJournal.Binding(s.stagingId,s.sha256,s.sizeBytes,ID,PUB,VER,API,CAT,
   Arrays.asList("storage.private@1","ui.panel.present@1"));
 }
 @Test public void duplicateTransactionCannotBindSameStagedPackage()throws Exception{
  File d=temporary.newFolder("duplicate-staging-binding");
  PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction original=j.create(binding(s));
  try{journal(d).create(binding(s));fail("A staged package must have at most one transaction journal");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("already has a transaction"));}
  assertEquals(1,journal(d).listTransactions().size());
  assertEquals(original.id,journal(d).findByStagingId(s.stagingId).id);
  assertEquals(PluginInstallTransactionJournal.State.STAGED,journal(d).get(original.id).state);
 }
 @Test public void listTransactionsRejectsLegacyDuplicateActivePackageIdentitiesBeforeRecovery()throws Exception{
  File d=temporary.newFolder("legacy-duplicate-active-package");
  PluginPackageStagingStore.StagedPackage original=stage(d);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction tx=j.create(binding(original));
  File directory=new File(d,"transactions");
  File originalFile=new File(directory,"syntax-install-transaction-"+tx.id+".json");
  String duplicateId="00000000-0000-0000-0000-000000000003";
  org.json.JSONObject duplicate=new org.json.JSONObject(
          new String(java.nio.file.Files.readAllBytes(originalFile.toPath()),StandardCharsets.UTF_8))
          .put("id",duplicateId);
  duplicate.getJSONObject("binding").put("stagingId",duplicateId+".zip");
  java.nio.file.Files.write(new File(directory,"syntax-install-transaction-"+duplicateId+".json").toPath(),
          duplicate.toString().getBytes(StandardCharsets.UTF_8));
  try{j.listTransactions();fail("Startup recovery must reject duplicate active package identities");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("Multiple active transactions"));}
  assertEquals(PluginInstallTransactionJournal.State.STAGED,j.get(tx.id).state);
  assertEquals(PluginInstallTransactionJournal.State.STAGED,j.get(duplicateId).state);
 }

 @Test public void createRejectsConcurrentReviewForSamePackageIdentityAcrossDifferentStagingIds()throws Exception{
  File d=temporary.newFolder("duplicate-active-package-identity");
  PluginPackageStagingStore.StagedPackage first=stage(d);
  PluginPackageStagingStore.StagedPackage second=stage(d);
  assertNotEquals(first.stagingId,second.stagingId);
  assertEquals(first.sha256,second.sha256);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction original=j.create(binding(first));
  try{j.create(binding(second));fail("The exact same package must not have two active review transactions");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("exact package identity"));}
  assertEquals(1,j.listTransactions().size());
  assertEquals(original.id,j.findByStagingId(first.stagingId).id);
 }

 @Test public void createAllowsSamePackageIdentityAfterPriorTransactionIsRolledBack()throws Exception{
  File d=temporary.newFolder("new-review-after-rollback");
  PluginPackageStagingStore.StagedPackage first=stage(d);
  PluginPackageStagingStore.StagedPackage second=stage(d);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction original=j.create(binding(first));
  j.requestRollback(original.id);
  j.completeRollback(original.id);

  PluginInstallTransactionJournal.Transaction next=j.create(binding(second));

  assertNotEquals(original.id,next.id);
  assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,j.get(original.id).state);
  assertEquals(PluginInstallTransactionJournal.State.STAGED,j.get(next.id).state);
  assertEquals(2,j.listTransactions().size());
 }

 @Test public void createRejectsPreexistingDuplicateStagingBindingsBeforeAddingAnotherRecord()throws Exception{
  File d=temporary.newFolder("create-on-ambiguous-journal");
  PluginPackageStagingStore.StagedPackage original=stage(d);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction tx=j.create(binding(original));
  File directory=new File(d,"transactions");
  File originalFile=new File(directory,"syntax-install-transaction-"+tx.id+".json");
  org.json.JSONObject duplicate=new org.json.JSONObject(
          new String(java.nio.file.Files.readAllBytes(originalFile.toPath()),StandardCharsets.UTF_8))
          .put("id","00000000-0000-0000-0000-000000000002");
  java.nio.file.Files.write(new File(directory,
          "syntax-install-transaction-00000000-0000-0000-0000-000000000002.json").toPath(),
          duplicate.toString().getBytes(StandardCharsets.UTF_8));
  PluginPackageStagingStore.StagedPackage next=stage(d);
  PluginInstallTransactionJournal.Binding distinctIdentity=new PluginInstallTransactionJournal.Binding(
          next.stagingId,next.sha256,next.sizeBytes,ID,"org.example.otherpublisher",VER,API,CAT,
          Arrays.asList("storage.private@1","ui.panel.present@1"));
  try{
   j.create(distinctIdentity);
   fail("A corrupt journal with duplicate staging bindings must not accept another transaction");
  }catch(java.io.IOException expected){
   assertTrue(expected.getMessage().contains("Multiple transactions"));
  }
  assertEquals(2,directory.listFiles((dir,name)->name.startsWith("syntax-install-transaction-")
          && name.endsWith(".json")).length);
  try{j.listTransactions();fail("Duplicate staging bindings must remain rejected");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("Multiple transactions"));}
 }

 @Test public void persistsBindingAndRecoversAfterReopen()throws Exception{
  File d=temporary.newFolder("restart");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  PluginInstallTransactionJournal.Transaction r=journal(d).get(t.id);
  assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,r.state);assertEquals(s.sha256,r.binding.sha256);
  assertEquals(Arrays.asList("storage.private@1","ui.panel.present@1"),r.binding.requestedCapabilities);
 }
 @Test public void startupReclaimsOnlyAbandonedJournalTemporaryFiles()throws Exception{
  File d=temporary.newFolder("abandoned-journal-temp");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);PluginInstallTransactionJournal.Transaction t=j.create(binding(s));
  File dir=new File(d,"transactions");
  File abandoned=new File(dir,"syntax-install-transaction-crash.tmp");
  try(FileOutputStream out=new FileOutputStream(abandoned)){out.write("partial-json".getBytes(StandardCharsets.UTF_8));}
  assertTrue(abandoned.isFile());
  java.util.List<PluginInstallTransactionJournal.Transaction> recovered=journal(d).listTransactions();
  assertFalse("A temp file left by process death must be reclaimed under the journal lock",abandoned.exists());
  assertEquals(1,recovered.size());
  assertEquals(t.id,recovered.get(0).id);
  assertEquals(PluginInstallTransactionJournal.State.STAGED,recovered.get(0).state);
 }
 @Test public void startupRejectsLinkedAbandonedJournalTemporaryFileWithoutTouchingTarget()throws Exception{
  File d=temporary.newFolder("linked-abandoned-journal-temp");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);j.create(binding(s));
  File dir=new File(d,"transactions"),target=new File(dir,"temp-target");
  byte[] sentinel="preserve-temp-target".getBytes(StandardCharsets.UTF_8);
  try(FileOutputStream out=new FileOutputStream(target)){out.write(sentinel);}
  File linked=new File(dir,"syntax-install-transaction-attacker.tmp");
  try{java.nio.file.Files.createSymbolicLink(linked.toPath(),target.toPath());}
  catch(UnsupportedOperationException|java.io.IOException|SecurityException unavailable){
   org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment",unavailable);
  }
  try{journal(d).listTransactions();fail("Linked temp journal entry must fail closed");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("temporary journal entry"));}
  assertTrue(java.nio.file.Files.isSymbolicLink(linked.toPath()));
  assertArrayEquals(sentinel,java.nio.file.Files.readAllBytes(target.toPath()));
 }
 @Test public void consentMustMatchExactTransactionDigest()throws Exception{
  File d=temporary.newFolder("consent-mismatch");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  LocalPluginInstallConsentStore c=new LocalPluginInstallConsentStore(new File(d,"consents"));
  c.recordExplicitConsent(ID,PUB,VER,repeat('b',64),1234L);
  try{j.recordConsent(t.id,c);fail("Expected digest binding rejection");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("Exact package consent"));}
  assertEquals(PluginInstallTransactionJournal.State.PREFLIGHTED,j.get(t.id).state);
 }
 @Test public void exactConsentAdvancesOnlyToReviewPending()throws Exception{
  File d=temporary.newFolder("consent-match");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  LocalPluginInstallConsentStore c=new LocalPluginInstallConsentStore(new File(d,"consents"));c.recordExplicitConsent(ID,PUB,VER,s.sha256,1234L);
  assertEquals(PluginInstallTransactionJournal.State.CONSENTED,j.recordConsent(t.id,c).state);
  assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,j.requestAdmissionReview(t.id).state);
 }
 @Test public void rejectsOutOfOrderTransition()throws Exception{
  File d=temporary.newFolder("invalid-transition");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));
  try{j.requestAdmissionReview(t.id);fail("Expected transition rejection");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("Invalid transaction transition"));}
  assertEquals(PluginInstallTransactionJournal.State.STAGED,j.get(t.id).state);
 }
 @Test public void rollbackIsIdempotentAndCrashRecoverable()throws Exception{
  File d=temporary.newFolder("rollback-recovery");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  assertEquals(PluginInstallTransactionJournal.State.ROLLBACK_PENDING,j.requestRollback(t.id).state);
  assertEquals(PluginInstallTransactionJournal.State.ROLLBACK_PENDING,journal(d).get(t.id).state);
  assertEquals(PluginInstallTransactionJournal.State.ROLLBACK_PENDING,j.requestRollback(t.id).state);
  assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,j.completeRollback(t.id).state);
  assertEquals(PluginInstallTransactionJournal.State.ROLLED_BACK,journal(d).get(t.id).state);
 }
 @Test public void corruptJournalFailsClosed()throws Exception{
  File d=temporary.newFolder("corrupt-journal");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));
  File f=new File(new File(d,"transactions"),"syntax-install-transaction-"+t.id+".json");
  java.nio.file.Files.write(f.toPath(),"{broken".getBytes(StandardCharsets.UTF_8));
  try{journal(d).get(t.id);fail("Expected corrupt journal rejection");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("corrupt"));}
 }
 @Test public void admissionBoundaryChecksTrustApiCatalogueAndConsentWithoutAdmitting()throws Exception{
  File d=temporary.newFolder("admission-boundary");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  LocalPluginInstallConsentStore c=new LocalPluginInstallConsentStore(new File(d,"consents"));c.recordExplicitConsent(ID,PUB,VER,s.sha256,1234L);
  j.recordConsent(t.id,c);PluginInstallTransactionJournal.Transaction consented=j.requestAdmissionReview(t.id);
  assertFalse(PluginHostAdmissionDecision.evaluate(consented,s,c,false,java.util.Collections.emptyMap(),API,CAT).isEligible());
  assertFalse(PluginHostAdmissionDecision.evaluate(consented,s,c,true,supported("1"),"9.9.9",CAT).isEligible());
  assertFalse(PluginHostAdmissionDecision.evaluate(consented,s,c,true,supported("1"),API,"9.9.9").isEligible());
  assertFalse(PluginHostAdmissionDecision.evaluate(consented,s,c,true,supported("2"),API,CAT).isEligible());
  assertTrue(PluginHostAdmissionDecision.evaluate(consented,s,c,true,supported("1"),API,CAT).isEligible());
  assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,j.get(t.id).state);
 }

 @Test public void revokedConsentDeniesReadOnlyAdmissionEligibility()throws Exception{
  File d=temporary.newFolder("revoked-consent");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  LocalPluginInstallConsentStore c=new LocalPluginInstallConsentStore(new File(d,"consents"));
  c.recordExplicitConsent(ID,PUB,VER,s.sha256,1234L);j.recordConsent(t.id,c);
  PluginInstallTransactionJournal.Transaction pending=j.requestAdmissionReview(t.id);
  assertTrue(c.revoke(ID,PUB,VER,s.sha256));
  PluginHostAdmissionDecision.Decision decision=PluginHostAdmissionDecision.evaluate(
   pending,s,c,true,supported("1"),API,CAT);
  assertFalse(decision.isEligible());
  assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,j.get(t.id).state);
 }
 @Test public void missingAdmissionEvidenceFailsClosedWithoutJournalMutation()throws Exception{
  File d=temporary.newFolder("missing-admission-evidence");PluginPackageStagingStore.StagedPackage s=stage(d);PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction t=j.create(binding(s));j.markPreflighted(t.id);
  LocalPluginInstallConsentStore c=new LocalPluginInstallConsentStore(new File(d,"consents"));
  c.recordExplicitConsent(ID,PUB,VER,s.sha256,1234L);j.recordConsent(t.id,c);
  PluginInstallTransactionJournal.Transaction pending=j.requestAdmissionReview(t.id);
  assertFalse(PluginHostAdmissionDecision.evaluate(null,s,c,true,supported("1"),API,CAT).isEligible());
  assertFalse(PluginHostAdmissionDecision.evaluate(pending,s,null,true,supported("1"),API,CAT).isEligible());
  assertEquals(PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING,j.get(t.id).state);
 }

 @Test public void linkedJournalFailsClosedWithoutReadingTarget()throws Exception{
  File d=temporary.newFolder("linked-journal");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);PluginInstallTransactionJournal.Transaction t=j.create(binding(s));
  File dir=new File(d,"transactions");
  File record=new File(dir,"syntax-install-transaction-"+t.id+".json");
  File target=new File(dir,"outside-record.json");
  java.nio.file.Files.move(record.toPath(),target.toPath());
  java.nio.file.Files.createSymbolicLink(record.toPath(),target.toPath());
  try{journal(d).get(t.id);fail("Expected linked journal rejection");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("unavailable"));}
 }
 @Test public void oversizedJournalFailsClosedWithBoundedRead()throws Exception{
  File d=temporary.newFolder("oversized-journal");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);PluginInstallTransactionJournal.Transaction t=j.create(binding(s));
  File record=new File(new File(d,"transactions"),"syntax-install-transaction-"+t.id+".json");
  byte[] oversized=new byte[16385];Arrays.fill(oversized,(byte)' ');
  java.nio.file.Files.write(record.toPath(),oversized);
  try{journal(d).get(t.id);fail("Expected oversized journal rejection");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("size limit"));}
 }

 @Test public void journalTempRecoveryFailsClosedBeforeScanningOversizedDirectory()throws Exception{
  File d=temporary.newFolder("oversized-temp-recovery-directory");
  File journalDirectory=new File(d,"transactions");
  assertTrue(journalDirectory.mkdirs());
  PluginInstallTransactionJournal j=journal(d);
  for(int i=0;i<1024;i++){
   File unrelated=new File(journalDirectory,"unrelated-"+i);
   assertTrue(unrelated.createNewFile());
  }
  File abandoned=new File(journalDirectory,"syntax-install-transaction-crash.tmp");
  try(FileOutputStream out=new FileOutputStream(abandoned)){out.write("partial".getBytes(StandardCharsets.UTF_8));}
  try{j.listTransactions();fail("Expected bounded journal directory recovery");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("directory entry limit"));}
  assertTrue("Oversized recovery must fail before deleting any temp entry",abandoned.isFile());
 }
 @Test public void abandonedAtomicWriteTemporaryIsCleanedDuringRecovery()throws Exception{
  File d=temporary.newFolder("abandoned-temp");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);PluginInstallTransactionJournal.Transaction tx=j.create(binding(s));
  File directory=new File(d,"transactions");
  File abandoned=new File(directory,"syntax-install-transaction-crash.tmp");
  try(FileOutputStream out=new FileOutputStream(abandoned)){out.write("incomplete".getBytes(StandardCharsets.UTF_8));}
  assertEquals(1,journal(d).listTransactions().size());
  assertFalse("A temp file left by process death must be reclaimed under the journal lock",abandoned.exists());
  assertEquals(tx.id,journal(d).get(tx.id).id);
 }

 @Test public void transactionLimitCountsRecordsNotTheLockFile()throws Exception{
  File d=temporary.newFolder("record-limit");PluginPackageStagingStore.StagedPackage s=stage(d);
  PluginInstallTransactionJournal j=journal(d);PluginInstallTransactionJournal.Transaction template=j.create(binding(s));
  File directory=new File(d,"transactions");
  File templateFile=new File(directory,"syntax-install-transaction-"+template.id+".json");
  String json=new String(java.nio.file.Files.readAllBytes(templateFile.toPath()),StandardCharsets.UTF_8);
  for(int i=1;i<512;i++){
   String id=String.format(java.util.Locale.ROOT,"00000000-0000-0000-0000-%012d",i);
   org.json.JSONObject copiedRecord=new org.json.JSONObject(json).put("id",id);
   copiedRecord.getJSONObject("binding").put("stagingId",id+".zip");
   copiedRecord.getJSONObject("binding").put("pluginId","com.example.synthetic"+i);
   String copy=copiedRecord.toString();
   java.nio.file.Files.write(new File(directory,"syntax-install-transaction-"+id+".json").toPath(),
           copy.getBytes(StandardCharsets.UTF_8));
  }
  assertEquals("512 durable records plus the lock file fit the documented record bound",
          512,j.listTransactions().size());
  PluginPackageStagingStore.StagedPackage next=stage(d);
  PluginInstallTransactionJournal.Binding nextBinding=new PluginInstallTransactionJournal.Binding(
          next.stagingId,next.sha256,next.sizeBytes,ID,"org.example.otherpublisher",VER,API,CAT,
          Arrays.asList("storage.private@1","ui.panel.present@1"));
  try{j.create(nextBinding);fail("Expected create to enforce the transaction record bound");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("record limit"));}
  String overflowId="00000000-0000-0000-0000-999999999999";
  org.json.JSONObject overflowRecord=new org.json.JSONObject(json).put("id",overflowId);
  overflowRecord.getJSONObject("binding").put("stagingId",overflowId+".zip");
  overflowRecord.getJSONObject("binding").put("pluginId","com.example.overflow");
  String overflow=overflowRecord.toString();
  java.nio.file.Files.write(new File(directory,"syntax-install-transaction-"+overflowId+".json").toPath(),
          overflow.getBytes(StandardCharsets.UTF_8));
  try{j.listTransactions();fail("Expected transaction record bound enforcement");}
  catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("record limit"));}
 }

 @Test public void listTransactionsRejectsLinkedJournalRecordAndPreservesTarget()throws Exception{
  File d=temporary.newFolder("linked-journal-list-recovery");
  PluginPackageStagingStore.StagedPackage staged=stage(d);
  PluginInstallTransactionJournal j=journal(d);
  PluginInstallTransactionJournal.Transaction tx=j.create(binding(staged));
  File directory=new File(d,"transactions");
  File record=new File(directory,"syntax-install-transaction-"+tx.id+".json");
  File target=new File(directory,"preserved-target.json");
  byte[] sentinel="do-not-follow-or-delete".getBytes(StandardCharsets.UTF_8);
  java.nio.file.Files.move(record.toPath(),target.toPath());
  java.nio.file.Files.write(target.toPath(),sentinel);
  try{
   java.nio.file.Files.createSymbolicLink(record.toPath(),target.toPath());
  }catch(UnsupportedOperationException|java.io.IOException|SecurityException unavailable){
   org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment",unavailable);
  }

  try{
   journal(d).listTransactions();
   fail("Startup transaction enumeration must reject linked journal records");
  }catch(java.io.IOException expected){
   assertTrue(expected.getMessage().contains("Invalid transaction journal entry"));
  }

  assertTrue("The suspicious journal link must remain available for investigation",
          java.nio.file.Files.isSymbolicLink(record.toPath()));
  assertArrayEquals("Recovery must not follow or mutate the link target",
          sentinel,java.nio.file.Files.readAllBytes(target.toPath()));
  assertTrue("A failed journal scan must not clean up staged package evidence",staged.isIntact());
 }
 private static String repeat(char c,int n){char[] a=new char[n];Arrays.fill(a,c);return new String(a);}
}
