package dev.nxnative.android;

import android.content.Context;
import android.util.AtomicFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;

import javax.crypto.SecretKey;

/**
 * Encrypted local-only NEON EDEN save storage.
 *
 * Uses app-private no-backup storage, atomic writes and a non-exportable
 * Android Keystore key. Never store online equipment, World CRED, ICP
 * entitlements or online asset ownership in this file.
 */
public final class AndroidLocalSaveVault {
    private static final String DIRECTORY = "neon_eden_local";
    private static final String SAVE_NAME = "local_world_v1.dat";
    private static final long MAX_SAVE_BYTES = 64L * 1024L * 1024L;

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

        AtomicFile atomicFile = new AtomicFile(new File(directory, SAVE_NAME));
        FileOutputStream output = null;
        try {
            output = atomicFile.startWrite();
            output.write(envelope);
            output.flush();
            atomicFile.finishWrite(output);
        } catch (IOException | RuntimeException failure) {
            if (output != null) atomicFile.failWrite(output);
            throw failure;
        }
    }

    /** Returns null only when no save exists. Authentication errors are surfaced. */
    public static byte[] load(Context context) throws IOException, GeneralSecurityException {
        if (context == null) throw new IllegalArgumentException("context is required");
        File file = new File(new File(context.getNoBackupFilesDir(), DIRECTORY), SAVE_NAME);
        if (!file.exists()) return null;
        if (file.length() < 1L || file.length() > MAX_SAVE_BYTES) {
            throw new IOException("Local save size is outside the allowed range");
        }

        AtomicFile atomicFile = new AtomicFile(file);
        byte[] envelope;
        try (FileInputStream input = atomicFile.openRead();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
                if (output.size() > MAX_SAVE_BYTES) {
                    throw new IOException("Local save exceeds maximum size");
                }
            }
            envelope = output.toByteArray();
        }

        SecretKey key = AndroidLocalSaveKeyStore.getOrCreateKey();
        return LocalSaveCrypto.decrypt(envelope, key);
    }

    /** Local save deletion does not remove the Keystore key or online account. */
    public static boolean deleteSave(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        File file = new File(new File(context.getNoBackupFilesDir(), DIRECTORY), SAVE_NAME);
        AtomicFile atomicFile = new AtomicFile(file);
        if (!file.exists()) return true;
        return atomicFile.getBaseFile().delete();
    }
}
