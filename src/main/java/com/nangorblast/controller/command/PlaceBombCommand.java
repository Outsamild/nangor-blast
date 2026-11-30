package com.nangorblast.controller.command;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.player.Player;

/** F02.3.1: pasang bomb jenis terpilih di tile tempat player berdiri. */
public class PlaceBombCommand implements PlayerCommand {

    private final BombManager bombs;

    public PlaceBombCommand(BombManager bombs) {
        this.bombs = bombs;
    }

    @Override
    public void execute(Player player) throws GameActionException {
        bombs.place(player);
    }
}
