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
    private static final String DEFAULT_SLOT = "local_world_v1";
    private static final long MAX_SAVE_BYTES = 64L * 1024L * 1024L;
    // AtomicFile provides crash safety, not inter-thread/process locking.
    private static final Object IO_LOCK = new Object();

    private AndroidLocalSaveVault() {}

    public static void save(Context context, byte[] plaintext, long sequence)
            throws IOException, GeneralSecurityException {
        save(context, DEFAULT_SLOT, plaintext, sequence);
    }

    /** Save one independent encrypted slot (slot names are restricted to prevent path traversal). */
    public static void save(Context context, String slot, byte[] plaintext, long sequence)
            throws IOException, GeneralSecurityException {
        if (context == null || plaintext == null) {
            throw new IllegalArgumentException("context and plaintext are required");
        }
        if (LocalSaveCrypto.envelopeLengthForPlaintext(plaintext.length) > MAX_SAVE_BYTES) {
            throw new IOException("Local save exceeds maximum size");
        }
        synchronized (IO_LOCK) {
            File file = getSlotFile(context, slot);
            File directory = file.getParentFile();
            if (!directory.exists() && !directory.mkdirs()) {
                throw new IOException("Unable to create local save directory");
            }
            SecretKey key = AndroidLocalSaveKeyStore.getOrCreateKey();
            byte[] envelope = LocalSaveCrypto.encrypt(plaintext, key, sequence);

            AtomicFile atomicFile = new AtomicFile(file);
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
    }

    /** Returns null only when the default save does not exist. Authentication errors are surfaced. */
    public static byte[] load(Context context) throws IOException, GeneralSecurityException {
        return load(context, DEFAULT_SLOT);
    }

    /** Load one independent encrypted slot. */
    public static byte[] load(Context context, String slot) throws IOException, GeneralSecurityException {
        if (context == null) throw new IllegalArgumentException("context is required");
        synchronized (IO_LOCK) {
            File file = getSlotFile(context, slot);
            // A crash during AtomicFile.startWrite() may leave the old save in
            // .bak while the base path is temporarily absent. Do not report this
            // as a missing save: let openRead() perform its recovery first.
            if (!hasAnySaveFile(file)) return null;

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
    }

    /** Local save deletion does not remove the Keystore key or online account. */
    public static boolean deleteSave(Context context) {
        return deleteSave(context, DEFAULT_SLOT);
    }

    public static boolean deleteSave(Context context, String slot) {
        if (context == null) throw new IllegalArgumentException("context is required");
        synchronized (IO_LOCK) {
            File file = getSlotFile(context, slot);
            AtomicFile atomicFile = new AtomicFile(file);
            File newFile = new File(file.getPath() + ".new");
            File backupFile = new File(file.getPath() + ".bak");
            // Delete through AtomicFile so interrupted-write sidecars cannot
            // restore a save that the user explicitly deleted.
            atomicFile.delete();
            return !file.exists() && !newFile.exists() && !backupFile.exists();
        }
    }

    private static boolean hasAnySaveFile(File file) {
        return file.exists()
                || new File(file.getPath() + ".bak").exists()
                || new File(file.getPath() + ".new").exists();
    }

    private static File getSlotFile(Context context, String slot) {
        if (slot == null || !slot.matches("[a-zA-Z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("save slot name is invalid");
        }
        File directory = new File(context.getNoBackupFilesDir(), DIRECTORY);
        return new File(directory, slot + ".dat");
    }
}
