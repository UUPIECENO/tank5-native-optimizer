package dev.nxnative.android;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.security.keystore.StrongBoxUnavailableException;

import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Creates a non-exportable per-install AES key in Android Keystore. */
public final class AndroidLocalSaveKeyStore {
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String ALIAS = "neon_eden_local_save_aes_gcm_v1";

    private AndroidLocalSaveKeyStore() {}

    public static SecretKey getOrCreateKey() throws GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance(PROVIDER);
        try {
            keyStore.load(null);
            java.security.Key existing = keyStore.getKey(ALIAS, null);
            if (existing instanceof SecretKey) return (SecretKey) existing;
        } catch (java.io.IOException e) {
            throw new GeneralSecurityException("Unable to open Android Keystore", e);
        } catch (java.security.cert.CertificateException e) {
            throw new GeneralSecurityException("Unable to load Android Keystore", e);
        } catch (java.security.UnrecoverableKeyException e) {
            throw new GeneralSecurityException("Local save key cannot be recovered", e);
        }

        try {
            return generateKey(true);
        } catch (StrongBoxUnavailableException unavailable) {
            // StrongBox is optional hardware. Fall back to the device Keystore
            // TEE/software-backed implementation without weakening AES-GCM.
            return generateKey(false);
        }
    }

    private static SecretKey generateKey(boolean strongBox) throws GeneralSecurityException {
        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
        KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true);
        if (strongBox) builder.setIsStrongBoxBacked(true);
        generator.init(builder.build());
        return generator.generateKey();
    }

    public static void deleteKey() throws GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance(PROVIDER);
        try {
            keyStore.load(null);
            if (keyStore.containsAlias(ALIAS)) keyStore.deleteEntry(ALIAS);
        } catch (java.io.IOException e) {
            throw new GeneralSecurityException("Unable to open Android Keystore", e);
        } catch (java.security.cert.CertificateException e) {
            throw new GeneralSecurityException("Unable to load Android Keystore", e);
        }
    }
}
