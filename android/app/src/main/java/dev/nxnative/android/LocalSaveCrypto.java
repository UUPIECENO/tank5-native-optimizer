package dev.nxnative.android;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Authenticated encryption envelope for local-only save data.
 * AES-GCM detects edits to ciphertext and metadata. It does not make a rooted
 * or instrumented device trustworthy and does not prevent replay of an older
 * valid save; online assets must therefore remain server-authoritative.
 */
public final class LocalSaveCrypto {
    private static final byte[] MAGIC = new byte[] {
            'N', 'E', 'O', 'N', 'S', 'V', '0', '1'
    };
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int HEADER_BYTES = 8 + 8 + NONCE_BYTES + 4;
    private static final int MIN_CIPHER_BYTES = 16;
    public static final int ENVELOPE_OVERHEAD_BYTES = HEADER_BYTES + MIN_CIPHER_BYTES;

    private LocalSaveCrypto() {}

    /** Exact AES-GCM envelope overhead for a plaintext byte array. */
    public static long envelopeLengthForPlaintext(int plaintextLength) {
        if (plaintextLength < 0) {
            throw new IllegalArgumentException("plaintext length must not be negative");
        }
        return (long) plaintextLength + ENVELOPE_OVERHEAD_BYTES;
    }

    public static byte[] encrypt(byte[] plaintext, SecretKey key, long sequence)
            throws GeneralSecurityException {
        if (plaintext == null || key == null) {
            throw new IllegalArgumentException("plaintext and key are required");
        }
        if (sequence < 0L) {
            throw new IllegalArgumentException("sequence must not be negative");
        }
        byte[] nonce = new byte[NONCE_BYTES];
        new SecureRandom().nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(buildAad(sequence));
        byte[] encrypted = cipher.doFinal(plaintext);

        ByteBuffer output = ByteBuffer.allocate(Math.addExact(HEADER_BYTES, encrypted.length))
                .order(ByteOrder.BIG_ENDIAN);
        output.put(MAGIC);
        output.putLong(sequence);
        output.put(nonce);
        output.putInt(encrypted.length);
        output.put(encrypted);
        return output.array();
    }

    public static byte[] decrypt(byte[] envelope, SecretKey key)
            throws GeneralSecurityException {
        if (envelope == null || key == null || envelope.length < HEADER_BYTES + MIN_CIPHER_BYTES) {
            throw new GeneralSecurityException("local save envelope is invalid or incomplete");
        }

        ByteBuffer input = ByteBuffer.wrap(envelope).order(ByteOrder.BIG_ENDIAN);
        byte[] magic = new byte[MAGIC.length];
        input.get(magic);
        for (int i = 0; i < MAGIC.length; i++) {
            if (magic[i] != MAGIC[i]) {
                throw new GeneralSecurityException("local save format is not recognized");
            }
        }

        long sequence = input.getLong();
        if (sequence < 0L) {
            throw new GeneralSecurityException("local save sequence is invalid");
        }
        byte[] nonce = new byte[NONCE_BYTES];
        input.get(nonce);
        int encryptedLength = input.getInt();
        if (encryptedLength < MIN_CIPHER_BYTES || encryptedLength != input.remaining()) {
            throw new GeneralSecurityException("local save length is invalid");
        }
        byte[] encrypted = new byte[encryptedLength];
        input.get(encrypted);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(buildAad(sequence));
        return cipher.doFinal(encrypted);
    }

    /**
     * Reads the untrusted sequence field from the envelope header.
     * The sequence is authenticated only after decrypt(envelope, key) succeeds.
     */
    public static long readSequence(byte[] envelope) throws GeneralSecurityException {
        if (envelope == null || envelope.length < HEADER_BYTES + MIN_CIPHER_BYTES) {
            throw new GeneralSecurityException("local save envelope is invalid or incomplete");
        }
        ByteBuffer input = ByteBuffer.wrap(envelope).order(ByteOrder.BIG_ENDIAN);
        byte[] magic = new byte[MAGIC.length];
        input.get(magic);
        for (int i = 0; i < MAGIC.length; i++) {
            if (magic[i] != MAGIC[i]) {
                throw new GeneralSecurityException("local save format is not recognized");
            }
        }
        long sequence = input.getLong();
        if (sequence < 0L) {
            throw new GeneralSecurityException("local save sequence is invalid");
        }
        return sequence;
    }

    private static byte[] buildAad(long sequence) {
        ByteBuffer aad = ByteBuffer.allocate(MAGIC.length + 8).order(ByteOrder.BIG_ENDIAN);
        aad.put(MAGIC);
        aad.putLong(sequence);
        return aad.array();
    }
}
