package dev.nxnative.android;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;

import javax.crypto.SecretKey;

/**
 * Encrypted local-only NEON EDEN save storage.
 *
 * Uses app-private no-backup storage plus a non-exportable Android Keystore
 * key. Never store online equipment, World CRED, ICP entitlements or online
 * asset ownership in this file.
 */
public final class AndroidLocalSaveVault {
    private static final String DIRECTORY = "neon_eden_local";
    private static final String SAVE_NAME = "local_world_v1.dat";
    private static final String TEMP_NAME = "local_world_v1.tmp";

    private AndroidLocalSaveVault() {}

    public static void save(Context context, byte[] plaintext, long sequence)
            throws IOException, GeneralSecurityException {
        if (context == null || plaintext == null) {
            throw new IllegalArgumentException("context and plaintext are required");
        }
        SecretKey key = AndroidLocalSaveKeyStore.getOrCreateKey();
        byte[] envelope = LocalSaveCrypto.encrypt(plaintext, key, sequence);

        File directory = new File(context.getNoBackupFilesDir(), DIRECTORY);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create local save directory");
        }

        File temporary = new File(directory, TEMP_NAME);
        File target = new File(directory, SAVE_NAME);
        try (FileOutputStream output = new FileOutputStream(temporary, false)) {
            output.write(envelope);
            output.flush();
            output.getFD().sync();
        }

        if (target.exists() && !target.delete()) {
            temporary.delete();
            throw new IOException("Unable to replace previous local save");
        }
        if (!temporary.renameTo(target)) {
            temporary.delete();
            throw new IOException("Unable to commit encrypted local save");
        }
    }

    /** Returns null only when no local save exists. Authentication errors throw. */
    public static byte[] load(Context context) throws IOException, GeneralSecurityException {
        if (context == null) throw new IllegalArgumentException("context is required");
        File file = new File(new File(context.getNoBackupFilesDir(), DIRECTORY), SAVE_NAME);
        if (!file.exists()) return null;
        long length = file.length();
        if (length < 1L || length > 64L * 1024L * 1024L) {
            throw new IOException("Local save size is outside the allowed range");
        }
        byte[] envelope = new byte[(int) length];
        try (FileInputStream input = new FileInputStream(file)) {
            int offset = 0;
            while (offset < envelope.length) {
                int count = input.read(envelope, offset, envelope.length - offset);
                if (count < 0) throw new IOException("Local save is truncated");
                offset += count;
            }
        }
        SecretKey key = AndroidLocalSaveKeyStore.getOrCreateKey();
        return LocalSaveCrypto.decrypt(envelope, key);
    }

    /** Deleting the local save is separate from deleting the encryption key. */
    public static boolean deleteSave(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        File file = new File(new File(context.getNoBackupFilesDir(), DIRECTORY), SAVE_NAME);
        return !file.exists() || file.delete();
    }
}
