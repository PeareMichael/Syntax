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
   if(!candidate.matches("(?i)^https?://.*")) return null;
  } else candidate="https://"+candidate;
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
   return validPort&&uri.getHost()!=null&&uri.getUserInfo()==null
       ?uri.toASCIIString():null;
  } catch(Exception ignored) { /* Invalid input is rejected. */ }
  return null;
 }
 private static boolean containsWhitespace(String value) {
  for(int i=0;i<value.length();i++) if(Character.isWhitespace(value.charAt(i))) return true;
  return false;
 }
 private static String search(String query) {
  return "https://duckduckgo.com/?q="+URLEncoder.encode(query,StandardCharsets.UTF_8);
 }
}
