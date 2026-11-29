package com.nangorblast.model.bomb;

import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.common.Position;

/** Tile tidak bisa ditempati bomb (F02.3 poin 5). */
public class InvalidBombPlacementException extends GameActionException {
    private static final long serialVersionUID = 1L;

    public InvalidBombPlacementException(Position p, String reason) {
        super("Tidak bisa memasang bomb di " + p + ": " + reason);
    }
}
