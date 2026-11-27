package com.dynes.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Stores operation metadata only. Passwords and file contents are never recorded. */
public final class OperationHistory {
    private static final Path HISTORY_FILE = Path.of(
            System.getProperty("user.home"), ".dynes", "history.log");
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private OperationHistory() { }

    public static synchronized void record(String operation, String algorithm,
                                           String inputName, String outputName,
                                           long bytes, long elapsedMillis, String result) {
        try {
            Files.createDirectories(HISTORY_FILE.getParent());
            String line = String.join(" | ", LocalDateTime.now().format(FORMAT),
                    clean(operation), clean(algorithm), clean(inputName), clean(outputName),
                    Long.toString(bytes), elapsedMillis + " ms", clean(result)) + System.lineSeparator();
            Files.writeString(HISTORY_FILE, line, StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // History is optional; encryption must not fail if the log cannot be written.
        }
    }

    public static synchronized List<String> readAll() throws IOException {
        if (!Files.exists(HISTORY_FILE)) return List.of("No operations recorded yet.");
        return Files.readAllLines(HISTORY_FILE, StandardCharsets.UTF_8);
    }

    private static String clean(String value) {
        return value == null ? "-" : value.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
