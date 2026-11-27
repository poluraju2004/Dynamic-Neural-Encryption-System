
package com.dynes.key_manager;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class KeyManager {

    public static int[] generateSubkeys(String password, int rounds) {

        int[] subkeys = new int[rounds];

        try {

            byte[] passwordBytes =
                    password.getBytes(StandardCharsets.UTF_8);

            for (int i = 0; i < rounds; i++) {

                MessageDigest digest =
                        MessageDigest.getInstance("SHA-256");

                digest.update(passwordBytes);

                digest.update(
                        String.valueOf(i).getBytes(StandardCharsets.UTF_8)
                );

                byte[] hash = digest.digest();

                ByteBuffer buffer = ByteBuffer.wrap(hash);

                buffer.order(ByteOrder.BIG_ENDIAN);

                subkeys[i] = buffer.getInt();

            }

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException("SHA-256 unavailable", e);

        }

        return subkeys;
    }
}
