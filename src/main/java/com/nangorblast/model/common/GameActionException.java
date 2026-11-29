package com.nangorblast.model.common;

/**
 * Aksi pemain gagal karena aturan permainan (kapasitas penuh, remote belum terbuka, ...).
 * Pesannya aman langsung ditampilkan ke pemain oleh view.
 */
public class GameActionException extends Exception {
    private static final long serialVersionUID = 1L;

    public GameActionException(String message) {
        super(message);
    }
}
