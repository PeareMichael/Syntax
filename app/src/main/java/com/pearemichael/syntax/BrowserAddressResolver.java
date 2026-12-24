package com.pearemichael.syntax;
import java.net.URI;
import java.net.IDN;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Resolves user-entered addresses without passing non-web schemes to WebView. */
public final class BrowserAddressResolver {
 public static final String HOME_URL="https://duckduckgo.com/";
 private BrowserAddressResolver() {}
 public static String resolve(String input) {
  if(input==null||input.trim().isEmpty()) return HOME_URL;
  String value=input.trim();
  if(containsWhitespace(value)) return search(value);
  String candidate=value;
  if(candidate.matches("(?i)^[a-z][a-z0-9+.-]*:.*")) {
   if(!candidate.matches("(?i)^https?://.*")) return search(value);
   if(candidate.regionMatches(true,0,"http://",0,7)) candidate="https://"+candidate.substring(7);
  } else candidate="https://"+candidate;
  try {
   URI uri=new URI(candidate);
   String scheme=uri.getScheme();
   if(uri.getHost()==null&&uri.getRawAuthority()!=null
       &&uri.getRawAuthority().indexOf('@')<0&&!uri.getRawAuthority().startsWith("[")){
    String authority=uri.getRawAuthority();
    String host=authority;
    int port=-1;
    int colon=authority.lastIndexOf(':');
    if(colon>0){
     String portText=authority.substring(colon+1);
     if(portText.matches("[0-9]+")){
      port=Integer.parseInt(portText);
      host=authority.substring(0,colon);
     }
    }
    String asciiHost=IDN.toASCII(host,IDN.USE_STD3_ASCII_RULES);
    uri=new URI(scheme,null,asciiHost,port,uri.getPath(),uri.getQuery(),uri.getFragment());
   }
   boolean secureWeb="https".equalsIgnoreCase(scheme);
   if(secureWeb&&uri.getHost()!=null&&uri.getUserInfo()==null) return uri.toASCIIString();
  } catch(Exception ignored) { /* Invalid input becomes a search query. */ }
  return search(value);
 }
 private static boolean containsWhitespace(String value) {
  for(int i=0;i<value.length();i++) if(Character.isWhitespace(value.charAt(i))) return true;
  return false;
 }
 private static String search(String query) {
  return "https://duckduckgo.com/?q="+URLEncoder.encode(query,StandardCharsets.UTF_8);
 }
}
