package com.nangorblast.controller.command;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.player.Player;

/** F02.3.3: ledakkan semua Remote Bomb aktif milik player. */
public class DetonateRemoteCommand implements PlayerCommand {

    private final BombManager bombs;

    public DetonateRemoteCommand(BombManager bombs) {
        this.bombs = bombs;
    }

    @Override
    public void execute(Player player) throws GameActionException {
        bombs.detonateRemote(player);
    }
}
