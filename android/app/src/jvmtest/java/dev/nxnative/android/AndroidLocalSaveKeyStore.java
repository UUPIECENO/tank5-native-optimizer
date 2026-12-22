package dev.nxnative.android;

import java.security.GeneralSecurityException;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Test-only replacement for the platform Android Keystore adapter. */
public final class AndroidLocalSaveKeyStore {
    private static SecretKey testKey;

    private AndroidLocalSaveKeyStore() {}

    public static SecretKey getOrCreateKey() throws GeneralSecurityException {
        if (testKey == null) {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);
            testKey = generator.generateKey();
        }
        return testKey;
    }

    public static void setKeyForTest(SecretKey key) {
        testKey = key;
    }
}
