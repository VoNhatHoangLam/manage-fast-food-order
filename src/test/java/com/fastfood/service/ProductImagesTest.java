package com.fastfood.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductImagesTest {
    @Test
    void savesOnlyVerifiedImagesUnderGeneratedNames(@TempDir Path directory) throws Exception {
        var storage = new ProductImages(directory);
        var valid = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", valid);
        String name = storage.save(new ByteArrayInputStream(valid.toByteArray()));
        Path stored = storage.find(name).orElseThrow();
        assertEquals(directory, stored.getParent());
        assertEquals(4, ImageIO.read(stored.toFile()).getWidth());
        assertTrue(storage.find("../other.png").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> storage.save(
                new ByteArrayInputStream("<h1>not an image</h1>".getBytes(StandardCharsets.UTF_8))));
        assertThrows(IllegalArgumentException.class, () -> storage.save(
                new ByteArrayInputStream(new byte[ProductImages.MAX_BYTES + 1])));
        var oversized = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4097, 1, BufferedImage.TYPE_INT_RGB), "png", oversized);
        assertThrows(IllegalArgumentException.class, () -> storage.save(new ByteArrayInputStream(oversized.toByteArray())));
    }
}
