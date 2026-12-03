package com.nangorblast.view.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;

import javax.swing.JPanel;

/**
 * Panel yang menggambar di "ukuran logis" tetap lalu diskalakan agar memenuhi jendela
 * (bingkai hitam bila rasio berbeda). Template Method: urutan menggambar diatur di sini,
 * subclass cukup mengisi paintLogical().
 */
abstract class ScaledPanel extends JPanel {
    private final int logicalWidth;
    private final int logicalHeight;

    protected ScaledPanel(int logicalWidth, int logicalHeight) {
        this.logicalWidth = logicalWidth;
        this.logicalHeight = logicalHeight;
        setPreferredSize(new Dimension(logicalWidth, logicalHeight));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
    }

    /** Faktor perbesaran: sisi yang paling sempit menentukan (lihat contoh hitungan). */
    protected double scale() {
        return Math.min(getWidth() / (double) logicalWidth, getHeight() / (double) logicalHeight);
    }

    private double offsetX() {
        return (getWidth() - logicalWidth * scale()) / 2;
    }

    private double offsetY() {
        return (getHeight() - logicalHeight * scale()) / 2;
    }

    @Override
    protected final void paintComponent(Graphics graphics) {   // subclass tidak boleh mengubah urutan ini
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(offsetX(), offsetY());
        double s = scale();
        g.scale(s, s);
        g.clipRect(0, 0, logicalWidth, logicalHeight);           // jangan menggambar di bingkai hitam
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);   // pixel art tetap tajam
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        paintLogical(g);                                                  // langkah yang diisi subclass
        g.dispose();
        Toolkit.getDefaultToolkit().sync();                      // Linux: kirim gambar ke layar segera
    }

    /** Menggambar dalam koordinat logis (0..logicalWidth, 0..logicalHeight). */
    protected abstract void paintLogical(Graphics2D g);

    protected int logicalWidth() {
        return logicalWidth;
    }

    protected int logicalHeight() {
        return logicalHeight;
    }
}