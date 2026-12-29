package com.pearemichael.syntax.plugin;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Provider;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

/**
 * Ed25519 public-key decoding and signature verification through a bundled software provider.
 *
 * Android's built-in AndroidKeyStore provider advertises Ed25519 but its KeyFactory rejects
 * portable X.509 public-key encodings. Some Android builds also ship a reduced BC provider with
 * no Ed25519 KeyFactory. Use a dedicated Bouncy Castle LTS provider instance instead of relying
 * on or changing the platform's global provider order.
 */
final class PluginEd25519Crypto {
    private static final Provider SOFTWARE_PROVIDER = new BouncyCastleProvider();

    private PluginEd25519Crypto() {}

    static PublicKey decodePublicKey(byte[] encoded) throws GeneralSecurityException {
        if (encoded == null || encoded.length == 0) {
            throw new InvalidKeySpecException("Ed25519 public key encoding is empty");
        }
        try {
            return KeyFactory.getInstance("Ed25519", SOFTWARE_PROVIDER)
                    .generatePublic(new X509EncodedKeySpec(encoded));
        } catch (GeneralSecurityException invalid) {
            throw new InvalidKeySpecException(
                    "Bouncy Castle could not decode the Ed25519 X.509 public key", invalid);
        }
    }

    static Signature newVerifier(PublicKey publicKey) throws GeneralSecurityException {
        if (publicKey == null) throw new InvalidKeySpecException("Ed25519 public key is missing");
        Signature verifier = Signature.getInstance("Ed25519", SOFTWARE_PROVIDER);
        verifier.initVerify(publicKey);
        return verifier;
    }
}
