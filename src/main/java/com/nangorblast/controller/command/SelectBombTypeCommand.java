package com.nangorblast.controller.command;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.player.Player;

/** F02.3.2: pilih jenis bomb untuk pemasangan berikutnya. */
public class SelectBombTypeCommand implements PlayerCommand {

    private final BombManager bombs;
    private final BombType type;

    public SelectBombTypeCommand(BombManager bombs, BombType type) {
        this.bombs = bombs;
        this.type = type;
    }

    @Override
    public void execute(Player player) throws GameActionException {
        bombs.selectType(player, type);
    }

    public BombType getType() {
        return type;
    }
}
