package com.nangorblast.model.bomb;

import com.nangorblast.model.common.GameActionException;

/** Kapasitas bomb milik player sudah terpakai semua (F02.3.1 kondisi gagal). */
public class BombCapacityExceededException extends GameActionException {
    private static final long serialVersionUID = 1L;

    public BombCapacityExceededException(int capacity) {
        super("Kapasitas bomb penuh (" + capacity + " bomb aktif).");
    }
}
