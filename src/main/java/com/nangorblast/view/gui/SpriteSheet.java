package com.nangorblast.view.gui;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * Memuat aset PNG dari resources/assets dan memperbesarnya ke ukuran tile (32px -> 64px)
 * dengan nearest-neighbor supaya pixel art tetap tajam. Hasil disimpan di cache.
 */
public final class SpriteSheet {
    public static final int TILE = 64;

    private final Map<String, BufferedImage> cache = new HashMap<>();

    /** Sprite seukuran satu tile. */
    public synchronized BufferedImage tile(String name) {
        return cache.computeIfAbsent(name, n -> scale(load(n), TILE, TILE));
    }

    /** Gambar asli tanpa diubah ukurannya (latar menu, layar menang/kalah, ikon). */
    public synchronized BufferedImage raw(String name) {
        return cache.computeIfAbsent("raw:" + name, n -> load(name));
    }

    private static BufferedImage load(String name) {
        String path = "/assets/" + name + ".png";
        try (InputStream in = SpriteSheet.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Aset tidak ditemukan: " + path);
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal memuat " + path, e);
        }
    }

    private static BufferedImage scale(Image src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);          // mode skala yang menjaga pixel tetap tajam
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();                              // bebaskan Graphics setelah selesai
        return out;
    }
}