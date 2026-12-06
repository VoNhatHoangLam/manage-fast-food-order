package com.fastfood.service;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class ProductImages {
    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int MAX_DIMENSION = 4096;
    private final Path directory;

    public ProductImages(Path directory) {
        this.directory = directory;
    }

    public String save(InputStream upload) throws IOException {
        var contents = upload.readNBytes(MAX_BYTES + 1);
        if (contents.length > MAX_BYTES) {
            throw new IllegalArgumentException("Ảnh phải nhỏ hơn hoặc bằng 5 MiB.");
        }
        ImageReader reader = null;
        String format;
        java.awt.image.BufferedImage image;
        try (var stream = new javax.imageio.stream.MemoryCacheImageInputStream(
                new java.io.ByteArrayInputStream(contents))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw invalidImage();
            }
            reader = readers.next();
            format = reader.getFormatName().toLowerCase(Locale.ROOT);
            if (!format.equals("jpeg") && !format.equals("png")) {
                throw invalidImage();
            }
            reader.setInput(stream, true, true);
            if (reader.getWidth(0) > MAX_DIMENSION || reader.getHeight(0) > MAX_DIMENSION) {
                throw new IllegalArgumentException("Kích thước ảnh tối đa là 4.096 × 4.096 pixel.");
            }
            image = reader.read(0);
        } catch (IOException exception) {
            throw invalidImage();
        } finally {
            if (reader != null) {
                reader.dispose();
            }
        }

        Files.createDirectories(directory);
        String name = UUID.randomUUID() + (format.equals("jpeg") ? ".jpg" : ".png");
        Path file = directory.resolve(name);
        try (var stored = Files.newOutputStream(file, java.nio.file.StandardOpenOption.CREATE_NEW)) {
            if (!ImageIO.write(image, format, stored)) {
                throw invalidImage();
            }
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanup) {
                exception.addSuppressed(cleanup);
            }
            throw exception;
        }
        return name;
    }

    public Optional<Path> find(String name) {
        if (name == null || !name.matches("[a-f0-9-]{36}\\.(jpg|png)")) {
            return Optional.empty();
        }
        Path file = directory.resolve(name);
        return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) ? Optional.of(file) : Optional.empty();
    }

    void discard(String name) throws IOException {
        Files.deleteIfExists(directory.resolve(name));
    }

    private static IllegalArgumentException invalidImage() {
        return new IllegalArgumentException("Tệp phải là ảnh JPEG hoặc PNG hợp lệ.");
    }
}
