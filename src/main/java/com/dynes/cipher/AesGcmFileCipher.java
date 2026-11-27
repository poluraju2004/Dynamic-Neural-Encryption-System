package com.dynes.cipher;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

/** Authenticated file encryption using PBKDF2-HMAC-SHA256 and AES-256-GCM. */
public final class AesGcmFileCipher {
    private static final byte[] MAGIC = new byte[]{'D','Y','N','E','S','G','C','M'};
    private static final int VERSION = 1;
    private static final int SALT_LENGTH = 16;
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_ITERATIONS = 310_000;
    private static final int BUFFER_SIZE = 64 * 1024;
    private static final SecureRandom RANDOM = new SecureRandom();

    @FunctionalInterface
    public interface ProgressListener { void onProgress(long processed, long total); }

    private AesGcmFileCipher() { }

    public static void encrypt(Path input, Path output, char[] password,
                               ProgressListener progress, BooleanSupplier cancelled)
            throws IOException, GeneralSecurityException {
        byte[] salt = new byte[SALT_LENGTH];
        byte[] nonce = new byte[NONCE_LENGTH];
        RANDOM.nextBytes(salt);
        RANDOM.nextBytes(nonce);
        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(header(salt, nonce));

        long total = Files.size(input);
        Path temp = temporarySibling(output);
        boolean completed = false;
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)));
             BufferedInputStream in = new BufferedInputStream(Files.newInputStream(input))) {
            out.write(header(salt, nonce));
            byte[] buffer = new byte[BUFFER_SIZE];
            long processed = 0;
            int count;
            while ((count = in.read(buffer)) != -1) {
                checkCancelled(cancelled);
                byte[] encrypted = cipher.update(buffer, 0, count);
                if (encrypted != null && encrypted.length > 0) out.write(encrypted);
                processed += count;
                report(progress, processed, total);
            }
            checkCancelled(cancelled);
            out.write(cipher.doFinal());
            completed = true;
        } catch (AEADBadTagException ex) {
            throw new GeneralSecurityException("Authentication failed while encrypting.", ex);
        } finally {
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(nonce, (byte) 0);
            if (!completed) Files.deleteIfExists(temp);
        }
        moveIntoPlace(temp, output);
        report(progress, total, total);
    }

    public static void decrypt(Path input, Path output, char[] password,
                               ProgressListener progress, BooleanSupplier cancelled)
            throws IOException, GeneralSecurityException {
        long total = Files.size(input);
        if (total < MAGIC.length + 1L + SALT_LENGTH + NONCE_LENGTH + 16L) {
            throw new IOException("This file is too short to be a valid DyNES AES-GCM file.");
        }

        Path temp = temporarySibling(output);
        boolean completed = false;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(input)))) {
            byte[] magic = in.readNBytes(MAGIC.length);
            int version = in.read();
            byte[] salt = in.readNBytes(SALT_LENGTH);
            byte[] nonce = in.readNBytes(NONCE_LENGTH);
            if (!Arrays.equals(magic, MAGIC) || version != VERSION || salt.length != SALT_LENGTH || nonce.length != NONCE_LENGTH) {
                throw new IOException("Unrecognized DyNES AES-GCM file format.");
            }
            SecretKey key = deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(header(salt, nonce));

            long payloadTotal = total - (MAGIC.length + 1L + SALT_LENGTH + NONCE_LENGTH);
            long processed = 0;
            try (BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(temp))) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    checkCancelled(cancelled);
                    byte[] plain = cipher.update(buffer, 0, count);
                    if (plain != null && plain.length > 0) out.write(plain);
                    processed += count;
                    report(progress, processed, payloadTotal);
                }
                checkCancelled(cancelled);
                // GCM authentication is checked here. A wrong password or modified file fails.
                out.write(cipher.doFinal());
            } catch (AEADBadTagException ex) {
                throw new GeneralSecurityException("Authentication failed. The password is incorrect or the file was modified.", ex);
            }
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(nonce, (byte) 0);
            completed = true;
        } finally {
            if (!completed) Files.deleteIfExists(temp);
        }
        moveIntoPlace(temp, output);
        report(progress, total, total);
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        if (password == null || password.length == 0) throw new GeneralSecurityException("Password cannot be empty.");
        PBEKeySpec spec = new PBEKeySpec(password, salt, KEY_ITERATIONS, 256);
        try {
            byte[] encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            try { return new SecretKeySpec(encoded, "AES"); }
            finally { Arrays.fill(encoded, (byte) 0); }
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] header(byte[] salt, byte[] nonce) {
        return ByteBuffer.allocate(MAGIC.length + 1 + salt.length + nonce.length)
                .put(MAGIC).put((byte) VERSION).put(salt).put(nonce).array();
    }

    private static Path temporarySibling(Path output) throws IOException {
        Path absolute = output.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent == null) parent = Path.of(".").toAbsolutePath();
        Files.createDirectories(parent);
        return Files.createTempFile(parent, ".dynes-", ".part");
    }

    private static void moveIntoPlace(Path temp, Path output) throws IOException {
        try {
            Files.move(temp, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, output, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void checkCancelled(BooleanSupplier cancelled) throws IOException {
        if (Thread.currentThread().isInterrupted() || (cancelled != null && cancelled.getAsBoolean())) {
            throw new IOException("Operation cancelled.");
        }
    }

    private static void report(ProgressListener listener, long processed, long total) {
        if (listener != null) listener.onProgress(processed, total);
    }
}
