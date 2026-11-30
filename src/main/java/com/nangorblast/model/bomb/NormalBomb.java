package com.nangorblast.model.bomb;

import static com.nangorblast.model.common.GameConstants.NORMAL_FUSE_SECONDS;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;

/** F02.2.1: meledak 3 detik setelah dipasang, jangkauan = blastRange player. */
public class NormalBomb extends Bomb {

    public NormalBomb(Player owner, Position position) {
        super(owner, position, owner.getBlastRange(), NORMAL_FUSE_SECONDS);
    }

    @Override
    public BombType getType() {
        return BombType.NORMAL;
    }

    @Override
    public char getSymbol() {
        return 'o';
    }
}
