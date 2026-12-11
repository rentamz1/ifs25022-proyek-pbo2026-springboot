package org.delcom.ifs25022springbootmotocareai;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DotEnv {

    private DotEnv() {
    }

    public static void load() {
        loadFromWorkingDirectory(Path.of("").toAbsolutePath().normalize());
    }

    static void loadFromWorkingDirectory(Path workingDirectory) {
        Path file = findEnvFile(workingDirectory);
        if (file != null) {
            load(file);
        }
    }

    static Path findEnvFile(Path workingDirectory) {
        Path local = workingDirectory.resolve(".env");
        if (Files.isRegularFile(local)) {
            return local;
        }
        Path parent = workingDirectory.getParent();
        if (parent == null) {
            return null;
        }
        Path parentFile = parent.resolve(".env");
        return Files.isRegularFile(parentFile) ? parentFile : null;
    }

    public static void load(Path path) {
        if (!Files.isRegularFile(path)) {
            return;
        }
        try {
            Files.readAllLines(path, StandardCharsets.UTF_8).forEach(DotEnv::apply);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca file .env", e);
        }
    }

    private static void apply(String line) {
        String text = line.strip();
        int separator = text.indexOf('=');
        if (text.startsWith("#") || separator < 1) {
            return;
        }
        String key = text.substring(0, separator).strip();
        // Variabel milik server tidak boleh ditimpa oleh file .env.
        if (System.getenv(key) == null && System.getProperty(key) == null) {
            System.setProperty(key, unquote(text.substring(separator + 1).strip()));
        }
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
