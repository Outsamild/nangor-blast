package com.nangorblast.controller.command;

/**
 * Tombol non-karakter (tidak punya huruf), misalnya tombol panah.
 * Sengaja dibuat sendiri, bukan memakai KeyType milik Lanterna atau KeyEvent milik Swing,
 * supaya KeyBindings bisa dipakai oleh tampilan CLI maupun GUI (B01).
 */
public enum SpecialKey {
    ARROW_UP,
    ARROW_DOWN,
    ARROW_LEFT,
    ARROW_RIGHT
}
