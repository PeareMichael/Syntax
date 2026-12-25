package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BrowserAddressResolverTest {
    @Test
    public void blankInputOpensHomePage() {
        assertEquals(BrowserAddressResolver.HOME_URL, BrowserAddressResolver.resolve("  "));
    }

    @Test
    public void domainDefaultsToHttps() {
        assertEquals("https://example.com/path", BrowserAddressResolver.resolve("example.com/path"));
    }

    @Test
    public void internationalDomainIsConvertedToAscii() {
        assertEquals("https://xn--bcher-kva.de/", BrowserAddressResolver.resolve("bücher.de"));
    }

    @Test
    public void internationalDomainPreservesRawPathQueryAndFragment() {
        assertEquals(
                "https://xn--bcher-kva.de/a%2Fb?q=x%2Fy#frag%2Fment",
                BrowserAddressResolver.resolve("bücher.de/a%2Fb?q=x%2Fy#frag%2Fment"));
    }

    @Test
    public void internationalDomainPreservesPort() {
        assertEquals(
                "https://xn--bcher-kva.de:8443/path",
                BrowserAddressResolver.resolve("https://bücher.de:8443/path"));
    }

    @Test
    public void domainPortPathAndFragmentArePreserved() {
        assertEquals(
                "https://example.com:8443/a%20b#section",
                BrowserAddressResolver.resolve("https://example.com:8443/a%20b#section"));
    }

    @Test
    public void explicitHttpAddressIsUpgradedToHttps() {
        assertEquals("https://example.com/", BrowserAddressResolver.resolve("http://example.com/"));
    }

    @Test
    public void plainWordsBecomeSearches() {
        assertEquals(
                "https://duckduckgo.com/?q=syntax+browser",
                BrowserAddressResolver.resolve("syntax browser"));
    }

    @Test
    public void nonWebSchemesBecomeSearches() {
        assertEquals(
                "https://duckduckgo.com/?q=javascript%3Aalert%281%29",
                BrowserAddressResolver.resolve("javascript:alert(1)"));
    }

    @Test
    public void httpAddressWithPortIsUpgradedToHttps() {
        assertEquals(
                "https://example.com:8080/path",
                BrowserAddressResolver.resolve("http://example.com:8080/path"));
    }

    @Test
    public void malformedWebAddressBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2F",
                BrowserAddressResolver.resolve("https://"));
    }

    @Test
    public void embeddedWhitespaceBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=example.com+somewhere",
                BrowserAddressResolver.resolve("example.com somewhere"));
    }

    @Test
    public void unsupportedFileSchemeBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=file%3A%2F%2F%2Fsdcard%2Fsecret.txt",
                BrowserAddressResolver.resolve("file:///sdcard/secret.txt"));
    }

    @Test
    public void credentialBearingUrlBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fuser%3Apass%40example.com",
                BrowserAddressResolver.resolve("https://user:pass@example.com"));
    }

    @Test
    public void ipv6LiteralAddressIsAccepted() {
        assertEquals(
                "https://[2001:db8::1]",
                BrowserAddressResolver.resolve("[2001:db8::1]"));
    }

    @Test
    public void outOfRangePortBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A65536%2F",
                BrowserAddressResolver.resolve("https://example.com:65536/"));
    }

    @Test
    public void internationalDomainWithOutOfRangePortBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fb%C3%BCcher.de%3A65536%2F",
                BrowserAddressResolver.resolve("https://bücher.de:65536/"));
    }

    @Test
    public void zeroPortBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A0%2F",
                BrowserAddressResolver.resolve("https://example.com:0/"));
    }

    @Test
    public void emptyPortBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3A%2F",
                BrowserAddressResolver.resolve("https://example.com:/"));
    }

    @Test
    public void uppercaseHttpSchemeIsUpgradedToHttps() {
        assertEquals(
                "https://example.com/",
                BrowserAddressResolver.resolve("HTTP://example.com/"));
    }

    @Test
    public void malformedPortBecomesSearch() {
        assertEquals(
                "https://duckduckgo.com/?q=https%3A%2F%2Fexample.com%3Abad",
                BrowserAddressResolver.resolve("https://example.com:bad"));
    }

    @Test
    public void searchQueryReservedCharactersAreEncoded() {
        assertEquals(
                "https://duckduckgo.com/?q=syntax+%26+browser%3F",
                BrowserAddressResolver.resolve("syntax & browser?"));
    }
    @Test
    public void bareHostWithPortDefaultsToHttps() {
        assertEquals("https://example.com:8080/path", BrowserAddressResolver.resolve("example.com:8080/path"));
    }

    @Test
    public void bareLocalhostWithPortDefaultsToHttps() {
        assertEquals("https://localhost:3000", BrowserAddressResolver.resolve("localhost:3000"));
    }

    @Test
    public void bareIpv4AddressWithPortDefaultsToHttps() {
        assertEquals("https://127.0.0.1:8080", BrowserAddressResolver.resolve("127.0.0.1:8080"));
    }

    @Test
    public void bareHostWithOutOfRangePortBecomesSearch() {
        assertEquals("https://duckduckgo.com/?q=example.com%3A70000", BrowserAddressResolver.resolve("example.com:70000"));
    }

}
