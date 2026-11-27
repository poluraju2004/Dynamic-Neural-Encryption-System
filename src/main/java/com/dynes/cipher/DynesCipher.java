package com.dynes.cipher;

import com.dynes.engines.CryptoEngine;
import com.dynes.key_manager.KeyManager;
import com.dynes.utils.Padding;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.BooleanSupplier;

/** Educational legacy Feistel implementation. Do not use for sensitive data. */
public class DynesCipher {
    private final int rounds;
    private final String engineType;
    private final int[] subkeys;

    @FunctionalInterface
    public interface ProgressListener { void onProgress(long processed, long total); }

    public DynesCipher(String password, int rounds, String engineType) {
        if (rounds < 1) throw new IllegalArgumentException("Rounds must be positive");
        if (!engineType.equals("standard") && !engineType.equals("chaos")) {
            throw new IllegalArgumentException("Unknown encryption algorithm");
        }
        this.rounds = rounds;
        this.engineType = engineType;
        this.subkeys = KeyManager.generateSubkeys(password, rounds);
    }

    private int fFunction(int right, int key) {
        return engineType.equals("chaos")
                ? CryptoEngine.chaosMath(right, key)
                : CryptoEngine.standardMath(right, key);
    }

    private byte[] feistelBlock(byte[] data, String mode) {
        ByteBuffer input = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN);
        int left = input.getInt();
        int right = input.getInt();
        for (int i = 0; i < rounds; i++) {
            int keyIndex = mode.equals("decrypt") ? rounds - 1 - i : i;
            int previousLeft = left;
            int previousRight = right;
            left = previousRight;
            right = previousLeft ^ fFunction(previousRight, subkeys[keyIndex]);
        }
        return ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN)
                .putInt(right).putInt(left).array();
    }

    public void processFile(String inputPath, String outputPath, String mode) throws IOException {
        processFile(Path.of(inputPath), Path.of(outputPath), mode, null, () -> false);
    }

    public void processFile(Path input, Path output, String mode,
                            ProgressListener progress, BooleanSupplier cancelled) throws IOException {
        if (!mode.equals("encrypt") && !mode.equals("decrypt")) {
            throw new IllegalArgumentException("Mode must be encrypt or decrypt");
        }
        Path inPath = input.toAbsolutePath().normalize();
        Path outPath = output.toAbsolutePath().normalize();
        if (!Files.isRegularFile(inPath)) throw new IOException("Input file not found.");
        if (inPath.equals(outPath)) throw new IOException("Input and output files must be different.");

        byte[] data = Files.readAllBytes(inPath);
        if (mode.equals("encrypt")) {
            data = Padding.pad(data);
        } else if (data.length == 0 || data.length % 8 != 0) {
            throw new IOException("Invalid encrypted file size.");
        }

        byte[] processed = new byte[data.length];
        Path parent = outPath.getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, ".dynes-legacy-", ".part");
        boolean completed = false;
        try {
            for (int i = 0; i < data.length; i += 8) {
                if (Thread.currentThread().isInterrupted() || (cancelled != null && cancelled.getAsBoolean())) {
                    throw new IOException("Operation cancelled.");
                }
                byte[] block = new byte[8];
                System.arraycopy(data, i, block, 0, 8);
                byte[] result = feistelBlock(block, mode);
                System.arraycopy(result, 0, processed, i, 8);
                if (progress != null) progress.onProgress(Math.min(i + 8L, data.length), data.length);
            }
            if (mode.equals("decrypt")) processed = Padding.unpad(processed);
            Files.write(temp, processed);
            try {
                Files.move(temp, outPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(temp, outPath, StandardCopyOption.REPLACE_EXISTING);
            }
            completed = true;
            if (progress != null) progress.onProgress(data.length, data.length);
        } finally {
            java.util.Arrays.fill(data, (byte) 0);
            java.util.Arrays.fill(processed, (byte) 0);
            if (!completed) Files.deleteIfExists(temp);
        }
    }
}
