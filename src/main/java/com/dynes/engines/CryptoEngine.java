
package com.dynes.engines;

public class CryptoEngine {

    private static final long UINT32_RANGE = 1L << 32;

    // Standard XOR + Circular Left Rotation
    public static int standardMath(int rightBlock, int subKey) {

        int mixed = rightBlock ^ subKey;

        return Integer.rotateLeft(mixed, 5);
    }

    // Logistic Map Chaos Algorithm
    public static int chaosMath(int rightBlock, int subKey) {

        int seed = rightBlock ^ subKey;

        long unsignedSeed = Integer.toUnsignedLong(seed);

        double x = unsignedSeed / (double) UINT32_RANGE;

        if (x == 0) {
            x = 0.1;
        }

        if (x == 1) {
            x = 0.9;
        }

        double r = 3.99;

        for (int i = 0; i < 5; i++) {
            x = r * x * (1 - x);
        }

        long result = (long) (x * UINT32_RANGE);

        return (int) result;
    }
}
