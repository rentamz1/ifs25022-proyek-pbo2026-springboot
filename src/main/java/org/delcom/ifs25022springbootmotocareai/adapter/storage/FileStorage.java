package org.delcom.ifs25022springbootmotocareai.adapter.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;

public class FileStorage {

    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        root = Path.of(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membuat folder unggahan", e);
        }
    }

    public Path root() {
        return root;
    }

    public String save(String originalName, InputStream input) throws ValidationException {
        String name = originalName == null ? "" : originalName;
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSIONS.contains(extension)) {
            throw new ValidationException("Format gambar harus JPG, PNG, atau WEBP");
        }
        try {
            byte[] content = input.readNBytes(MAX_BYTES + 1);
            if (content.length == 0 || content.length > MAX_BYTES) {
                throw new ValidationException("Ukuran gambar harus antara 1 byte dan 5 MB");
            }
            String fileName = UUID.randomUUID() + "." + extension;
            Files.write(root.resolve(fileName), content);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan gambar", e);
        }
    }
}
