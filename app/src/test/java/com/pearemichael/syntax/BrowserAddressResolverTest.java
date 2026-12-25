package com.pearemichael.syntax;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;
public class BrowserAddressResolverTest {
 @Test public void blankInputOpensHomePage(){assertEquals(BrowserAddressResolver.HOME_URL,BrowserAddressResolver.resolve("  "));}
 @Test public void domainDefaultsToHttps(){assertEquals("https://example.com/path",BrowserAddressResolver.resolve("example.com/path"));}
 @Test public void bareCommonHostnameDefaultsToCom(){assertEquals("https://google.com",BrowserAddressResolver.resolve("google"));}
 @Test public void bareSingleLabelHostnameIsNormalizedCaseInsensitively(){assertEquals("https://github.com",BrowserAddressResolver.resolve("GitHub"));}
 @Test public void multiwordPhraseStillUsesSearch(){assertEquals("https://duckduckgo.com/?q=best+browser",BrowserAddressResolver.resolve("best browser"));}
 @Test public void explicitHttpAddressIsPreserved(){assertEquals("http://example.com/",BrowserAddressResolver.resolve("http://example.com/"));}
 @Test public void bareDomainWithPortDefaultsToHttps(){assertEquals("https://example.com:8080",BrowserAddressResolver.resolve("example.com:8080"));}
 @Test public void localhostWithPortAndPathDefaultsToHttps(){assertEquals("https://localhost:3000/dev",BrowserAddressResolver.resolve("localhost:3000/dev"));}
 @Test public void bareHostWithInvalidPortBecomesSearch(){assertEquals("https://duckduckgo.com/?q=example.com%3Abad",BrowserAddressResolver.resolve("example.com:bad"));}
 @Test public void plainWordsBecomeSearches(){assertEquals("https://duckduckgo.com/?q=syntax+browser",BrowserAddressResolver.resolve("syntax browser"));}
 @Test public void nonWebSchemesBecomeSearches(){assertEquals("https://duckduckgo.com/?q=javascript%3Aalert%281%29",BrowserAddressResolver.resolve("javascript:alert(1)"));}
 @Test public void malformedWebAddressBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2F",BrowserAddressResolver.resolve("https://"));}
 @Test public void embeddedWhitespaceBecomesSearch(){assertEquals("https://duckduckgo.com/?q=example.com+somewhere",BrowserAddressResolver.resolve("example.com somewhere"));}
 @Test public void unsupportedFileSchemeBecomesSearch(){assertEquals("https://duckduckgo.com/?q=file%3A%2F%2F%2Fsdcard%2Fsecret.txt",BrowserAddressResolver.resolve("file:///sdcard/secret.txt"));}
 @Test public void credentialBearingUrlBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fuser%3Apass%40example.com",BrowserAddressResolver.resolve("https://user:pass@example.com"));}
 @Test public void idnDomainIsNormalizedToAscii(){assertEquals("https://xn--bcher-kva.example/path",BrowserAddressResolver.resolve("https://bücher.example/path"));}
 @Test public void idnDomainWithPortIsNormalizedToAscii(){assertEquals("https://xn--bcher-kva.example:8443/path",BrowserAddressResolver.resolve("https://bücher.example:8443/path"));}
 @Test public void invalidInternationalizedDomainIsRejected(){assertNull(BrowserAddressResolver.resolveWebAddress("https://bad_host.example"));}
 @Test public void ipv6LiteralAddressIsAccepted(){assertEquals("https://[2001:db8::1]",BrowserAddressResolver.resolve("[2001:db8::1]"));}
 @Test public void malformedPortBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3Abad",BrowserAddressResolver.resolve("https://example.com:bad"));}
 @Test public void searchQueryReservedCharactersAreEncoded(){assertEquals("https://duckduckgo.com/?q=syntax+%26+browser%3F",BrowserAddressResolver.resolve("syntax & browser?"));}
 @Test public void portAboveMaximumBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A65536",BrowserAddressResolver.resolve("https://example.com:65536"));}
 @Test public void portZeroBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A0",BrowserAddressResolver.resolve("https://example.com:0"));}
 @Test public void emptyExplicitPortBecomesSearch(){assertEquals("https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A",BrowserAddressResolver.resolve("https://example.com:"));}
 @Test public void homepageRejectsEmptyExplicitPort(){assertNull(BrowserAddressResolver.resolveWebAddress("https://example.com:"));}
 @Test public void maximumPortIsAccepted(){assertEquals("https://example.com:65535",BrowserAddressResolver.resolve("https://example.com:65535"));}
 @Test public void downloadUrlPreservesValidHttpAddress(){assertEquals("http://example.com/file.zip?token=abc",BrowserDownloadStore.normalizeDownloadUrl("http://example.com/file.zip?token=abc"));}
 @Test public void downloadUrlPreservesValidHttpsAddress(){assertEquals("https://example.com/file.zip",BrowserDownloadStore.normalizeDownloadUrl("https://example.com/file.zip"));}
 @Test public void downloadUrlNormalizesInternationalizedHost(){assertEquals("https://xn--bcher-kva.example/file.zip",BrowserDownloadStore.normalizeDownloadUrl("https://bücher.example/file.zip"));}
 @Test public void downloadUrlRejectsSchemeLessAddress(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("example.com/file.zip"));}
 @Test public void downloadUrlRejectsSearchText(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("download this file"));}
 @Test public void downloadUrlRejectsMalformedAddress(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://"));}
 @Test public void downloadUrlRejectsUnsupportedScheme(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("javascript:alert(1)"));}
 @Test public void downloadUrlRejectsCredentials(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://user:pass@example.com/file.zip"));}
 @Test public void downloadUrlRejectsMalformedPort(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://example.com:bad/file.zip"));}
 @Test public void downloadUrlRejectsEmptyPort(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://example.com:/file.zip"));}
 @Test public void downloadUrlRejectsZeroPort(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://example.com:0/file.zip"));}
 @Test public void downloadUrlRejectsOutOfRangePort(){assertNull(BrowserDownloadStore.normalizeDownloadUrl("https://example.com:65536/file.zip"));}
 @Test public void downloadUrlRejectsNullInput(){assertNull(BrowserDownloadStore.normalizeDownloadUrl(null));}
 @Test public void downloadFileNameRemovesPathTraversal(){assertEquals("_secret.txt",BrowserDownloadStore.sanitizeFileName("../secret.txt"));}
 @Test public void downloadFileNameReplacesUnsafeCharacters(){assertEquals("report__final_.pdf",BrowserDownloadStore.sanitizeFileName("report:/final?.pdf"));}
 @Test public void uniqueDownloadFileNameAddsTokenBeforeExtension(){assertEquals("report-abc123.pdf",BrowserDownloadStore.uniqueFileName("report.pdf","abc123"));}
 @Test public void uniqueDownloadFileNameStaysWithinLengthLimit(){assertEquals(120,BrowserDownloadStore.uniqueFileName(repeat("a",150)+".zip","123456789012").length());}
 private static String repeat(String value,int count){StringBuilder result=new StringBuilder();for(int i=0;i<count;i++)result.append(value);return result.toString();}

 @Test public void homepageDefaultsToHttps(){assertEquals("https://example.com",BrowserAddressResolver.resolveWebAddress("example.com"));}
 @Test public void homepagePreservesHttpScheme(){assertEquals("http://example.com/",BrowserAddressResolver.resolveWebAddress("http://example.com/"));}
 @Test public void homepageRejectsBlankInput(){assertNull(BrowserAddressResolver.resolveWebAddress(" "));}
 @Test public void homepageRejectsNonWebSchemes(){assertNull(BrowserAddressResolver.resolveWebAddress("javascript:alert(1)"));}
 @Test public void homepageRejectsJavascriptSchemeWithNumericSuffix(){assertNull(BrowserAddressResolver.resolveWebAddress("javascript:8080"));}
 @Test public void homepageRejectsCredentials(){assertNull(BrowserAddressResolver.resolveWebAddress("https://user:pass@example.com"));}
 @Test public void homepageRejectsOutOfRangePort(){assertNull(BrowserAddressResolver.resolveWebAddress("https://example.com:65536"));}
}
