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
 @Test public void unsupportedFileSchemeBecomesSearch(){assertEquals("https://duckduckgo.com/?q=file%3A%2F%2F%2Fsdcard%2Fsecret.txt",BrowserAddressResolver.resolve("file:///sdcard/secret.txt"));}
 @Test public void credentialBearingUrlBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fuser%3Apass%40example.com",BrowserAddressResolver.resolve("https://user:pass@example.com"));}
 @Test public void ipv6LiteralAddressIsAccepted(){assertEquals("https://[2001:db8::1]",BrowserAddressResolver.resolve("[2001:db8::1]"));}
 @Test public void malformedPortBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3Abad",BrowserAddressResolver.resolve("https://example.com:bad"));}
 @Test public void searchQueryReservedCharactersAreEncoded(){assertEquals("https://duckduckgo.com/?q=syntax+%26+browser%3F",BrowserAddressResolver.resolve("syntax & browser?"));}
 @Test public void domainWithPortDefaultsToHttps(){assertEquals("https://example.com:8080/path",BrowserAddressResolver.resolve("example.com:8080/path"));}
 @Test public void localhostWithPortDefaultsToHttps(){assertEquals("https://localhost:3000",BrowserAddressResolver.resolve("localhost:3000"));}
 @Test public void ipv4AddressWithPortDefaultsToHttps(){assertEquals("https://127.0.0.1:8080",BrowserAddressResolver.resolve("127.0.0.1:8080"));}
 @Test public void outOfRangeBarePortBecomesSearch(){assertEquals("https://duckduckgo.com/?q=example.com%3A70000",BrowserAddressResolver.resolve("example.com:70000"));}
}
