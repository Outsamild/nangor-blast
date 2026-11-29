package com.nangorblast.model.bomb;

import com.nangorblast.model.common.GameActionException;

/** DETONATE ditekan tanpa Remote Bomb aktif (F02.3.3 kondisi gagal). */
public class NoActiveRemoteBombException extends GameActionException {
    private static final long serialVersionUID = 1L;

    public NoActiveRemoteBombException() {
        super("Tidak ada Remote Bomb aktif untuk diledakkan.");
    }
}
