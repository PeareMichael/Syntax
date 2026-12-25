package com.pearemichael.syntax;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Resolves user-entered addresses without passing non-web schemes to WebView. */
public final class BrowserAddressResolver {
 public static final String HOME_URL="https://duckduckgo.com/";
 private BrowserAddressResolver() {}
 public static String resolve(String input) {
  if(input==null||input.trim().isEmpty()) return HOME_URL;
  String value=input.trim();
  String address=resolveWebAddress(value);
  return address==null?search(value):address;
 }
 /** Returns a normalized HTTP(S) address, or null when input is not a safe web address. */
 public static String resolveWebAddress(String input) {
  if(input==null||input.trim().isEmpty()) return null;
  String value=input.trim();
  if(containsWhitespace(value)) return null;
  String candidate=value;
  if(candidate.matches("(?i)^[a-z][a-z0-9+.-]*:.*")) {
   if(candidate.matches("(?i)^https?://.*")) {
    // Keep explicit HTTP(S) addresses unchanged.
   } else if(isHostPortInput(candidate)) {
    candidate="https://"+candidate;
   } else return null;
  } else {
   // A single DNS label is treated as a common .com hostname; phrases remain searches.
   if(candidate.matches("(?i)^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?$")
       &&candidate.matches("(?i).*[a-z].*"))
    candidate=candidate.toLowerCase(java.util.Locale.ROOT)+".com";
   candidate="https://"+candidate;
  }
  try {
   URI uri=new URI(candidate);
   String scheme=uri.getScheme();
   if(!("http".equalsIgnoreCase(scheme)||"https".equalsIgnoreCase(scheme))
       ||uri.getUserInfo()!=null)return null;
   if(uri.getHost()==null){
    String authority=uri.getRawAuthority();
    if(authority==null||authority.indexOf('@')>=0||authority.startsWith("["))return null;
    String host=authority,portSuffix="";
    int colon=authority.lastIndexOf(':');
    if(colon>=0){
     if(authority.indexOf(':')!=colon)return null;
     host=authority.substring(0,colon);
     String digits=authority.substring(colon+1);
     if(digits.isEmpty()||!digits.matches("[0-9]+"))return null;
     int parsedPort=Integer.parseInt(digits);
     if(parsedPort<1||parsedPort>65535)return null;
     portSuffix=":"+parsedPort;
    }
    String asciiHost=java.net.IDN.toASCII(host,java.net.IDN.USE_STD3_ASCII_RULES);
    if(asciiHost.isEmpty())return null;
    int authorityStart=candidate.indexOf("://")+3;
    int authorityEnd=candidate.length();
    for(char delimiter:new char[]{'/','?','#'}){
     int found=candidate.indexOf(delimiter,authorityStart);
     if(found>=0)authorityEnd=Math.min(authorityEnd,found);
    }
    candidate=candidate.substring(0,authorityStart)+asciiHost+portSuffix
        +candidate.substring(authorityEnd);
    uri=new URI(candidate);
   }
   int port=uri.getPort();
   boolean validPort=port==-1||(port>=1&&port<=65535);
   boolean emptyExplicitPort=uri.getRawAuthority()!=null
       &&uri.getRawAuthority().endsWith(":");
   return validPort&&!emptyExplicitPort&&uri.getHost()!=null&&uri.getUserInfo()==null
       ?uri.toASCIIString():null;
  } catch(Exception ignored) { /* Invalid input is rejected. */ }
  return null;
 }
 private static boolean isHostPortInput(String value) {
  int colon=value.indexOf(':');
  if(colon<=0)return false;
  String host=value.substring(0,colon).toLowerCase(java.util.Locale.ROOT);
  if(host.equals("http")||host.equals("https")||host.equals("javascript")
      ||host.equals("data")||host.equals("file")||host.equals("content")
      ||host.equals("intent")||host.equals("mailto")||host.equals("tel")
      ||host.equals("blob")||host.equals("about")||host.equals("ftp")
      ||host.equals("ws")||host.equals("wss"))return false;
  String remainder=value.substring(colon+1);
  int end=remainder.length();
  for(char delimiter:new char[]{'/','?','#'}){
   int found=remainder.indexOf(delimiter);
   if(found>=0)end=Math.min(end,found);
  }
  String portText=remainder.substring(0,end);
  if(!portText.matches("[0-9]+"))return false;
  try{
   int port=Integer.parseInt(portText);
   return port>=1&&port<=65535;
  }catch(NumberFormatException ignored){return false;}
 }
 private static boolean containsWhitespace(String value) {
  for(int i=0;i<value.length();i++) if(Character.isWhitespace(value.charAt(i))) return true;
  return false;
 }
 private static String search(String query) {
  return "https://duckduckgo.com/?q="+URLEncoder.encode(query,StandardCharsets.UTF_8);
 }
}
