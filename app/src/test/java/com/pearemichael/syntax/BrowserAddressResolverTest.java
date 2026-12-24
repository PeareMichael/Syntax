package com.pearemichael.syntax;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
public class BrowserAddressResolverTest {
 @Test public void blankInputOpensHomePage(){assertEquals(BrowserAddressResolver.HOME_URL,BrowserAddressResolver.resolve("  "));}
 @Test public void domainDefaultsToHttps(){assertEquals("https://example.com/path",BrowserAddressResolver.resolve("example.com/path"));}
 @Test public void explicitHttpAddressIsPreserved(){assertEquals("http://example.com/",BrowserAddressResolver.resolve("http://example.com/"));}
 @Test public void plainWordsBecomeSearches(){assertEquals("https://duckduckgo.com/?q=syntax+browser",BrowserAddressResolver.resolve("syntax browser"));}
 @Test public void nonWebSchemesBecomeSearches(){assertEquals("https://duckduckgo.com/?q=javascript%3Aalert%281%29",BrowserAddressResolver.resolve("javascript:alert(1)"));}
 @Test public void malformedWebAddressBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2F",BrowserAddressResolver.resolve("https://"));}
 @Test public void embeddedWhitespaceBecomesSearch(){assertEquals("https://duckduckgo.com/?q=example.com+somewhere",BrowserAddressResolver.resolve("example.com somewhere"));}
}
