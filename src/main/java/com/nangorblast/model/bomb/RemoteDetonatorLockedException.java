package com.nangorblast.model.bomb;

import com.nangorblast.model.common.GameActionException;

/** Memilih/memakai Remote Bomb sebelum mendapat Remote Detonator (F02.2.3 poin 1). */
public class RemoteDetonatorLockedException extends GameActionException {
    private static final long serialVersionUID = 1L;

    public RemoteDetonatorLockedException() {
        super("Remote Bomb belum bisa dipakai. Ambil Power-Up Remote Detonator dulu.");
    }
}
