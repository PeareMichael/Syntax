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
  if(containsWhitespace(value)) return search(value);
  String candidate=value;
  if(candidate.matches("(?i)^[a-z][a-z0-9+.-]*:.*")) {
   if(candidate.matches("(?i)^https?://.*")) {
    // Keep an explicitly supplied HTTP(S) scheme.
   } else if(isBareHostPort(candidate)) {
    candidate="https://"+candidate;
   } else return search(value);
  } else candidate="https://"+candidate;
  try {
   URI uri=new URI(candidate);
   String scheme=uri.getScheme();
   boolean web="http".equalsIgnoreCase(scheme)||"https".equalsIgnoreCase(scheme);
   if(web&&uri.getHost()!=null&&uri.getUserInfo()==null) return uri.toASCIIString();
  } catch(Exception ignored) { /* Invalid input becomes a search query. */ }
  return search(value);
 }
 private static boolean isBareHostPort(String value) {
  try {
   URI uri=new URI("https://"+value);
   int port=uri.getPort();
   return uri.getHost()!=null&&port>=1&&port<=65535;
  } catch(Exception ignored) {
   return false;
  }
 }
 private static boolean containsWhitespace(String value) {
  for(int i=0;i<value.length();i++) if(Character.isWhitespace(value.charAt(i))) return true;
  return false;
 }
 private static String search(String query) {
  return "https://duckduckgo.com/?q="+URLEncoder.encode(query,StandardCharsets.UTF_8);
 }
}
