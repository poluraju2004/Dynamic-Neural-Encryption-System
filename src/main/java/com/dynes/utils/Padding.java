
package com.dynes.utils;

import java.util.Arrays;

public class Padding {

    public static final int BLOCK_SIZE = 8;

    public static byte[] pad(byte[] data) {

        int paddingLength = BLOCK_SIZE - (data.length % BLOCK_SIZE);

        byte[] result = Arrays.copyOf(data, data.length + paddingLength);

        Arrays.fill(
                result,
                data.length,
                result.length,
                (byte) paddingLength);

        return result;
    }

    public static byte[] unpad(byte[] data) {

        if (data.length == 0 ||
                data.length % BLOCK_SIZE != 0) {

            throw new IllegalArgumentException(
                    "Invalid encrypted data");
        }

        int paddingLength = Byte.toUnsignedInt(data[data.length - 1]);

        if (paddingLength < 1 ||
                paddingLength > BLOCK_SIZE) {

            throw new IllegalArgumentException(
                    "Invalid password or corrupted file");
        }

        for (int i = data.length - paddingLength; i < data.length; i++) {

            if (Byte.toUnsignedInt(data[i]) != paddingLength) {

                throw new IllegalArgumentException(
                        "Invalid password or corrupted file");
            }
        }

        return Arrays.copyOf(
                data,
                data.length - paddingLength);
    }
}
