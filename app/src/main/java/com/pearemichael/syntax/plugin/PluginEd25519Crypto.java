package com.pearemichael.syntax.plugin;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Provider;
import java.security.Security;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.List;
import java.security.spec.X509EncodedKeySpec;

/**
 * Resolves Ed25519 operations through software providers that accept ordinary X.509 public keys.
 *
 * Android's AndroidKeyStore provider also advertises Ed25519, but its KeyFactory is for
 * keystore-managed keys and rejects X509EncodedKeySpec. Publisher public keys are portable
 * encoded keys, so they must be decoded and verified by a software provider instead.
 */
final class PluginEd25519Crypto {
    private PluginEd25519Crypto() {}

    static PublicKey decodePublicKey(byte[] encoded) throws GeneralSecurityException {
        if (encoded == null || encoded.length == 0) {
            throw new InvalidKeySpecException("Ed25519 public key encoding is empty");
        }
        GeneralSecurityException lastFailure = null;
        for (Provider provider : softwareProviders()) {
            try {
                return KeyFactory.getInstance("Ed25519", provider)
                        .generatePublic(new X509EncodedKeySpec(encoded));
            } catch (GeneralSecurityException unsupportedOrInvalid) {
                lastFailure = unsupportedOrInvalid;
            }
        }
        throw new InvalidKeySpecException(
                "No software provider accepted the Ed25519 public key", lastFailure);
    }

    static Signature newVerifier(PublicKey publicKey) throws GeneralSecurityException {
        if (publicKey == null) throw new InvalidKeySpecException("Ed25519 public key is missing");
        GeneralSecurityException lastFailure = null;
        for (Provider provider : softwareProviders()) {
            try {
                Signature verifier = Signature.getInstance("Ed25519", provider);
                verifier.initVerify(publicKey);
                return verifier;
            } catch (GeneralSecurityException unsupportedOrInvalid) {
                lastFailure = unsupportedOrInvalid;
            }
        }
        throw new NoSuchAlgorithmException(
                "No software provider can verify Ed25519 signatures", lastFailure);
    }

    private static Provider[] softwareProviders() {
        List<Provider> providers = new ArrayList<>(2);
        Provider bouncyCastle = Security.getProvider("BC");
        if (bouncyCastle != null) providers.add(bouncyCastle);
        Provider sunEc = Security.getProvider("SunEC");
        if (sunEc != null) providers.add(sunEc);
        return providers.toArray(new Provider[0]);
    }
}
