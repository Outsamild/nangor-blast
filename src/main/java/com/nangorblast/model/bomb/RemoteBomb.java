package com.nangorblast.model.bomb;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;

/**
 * F02.2.3: tidak meledak karena waktu (fuse tak terhingga); meledak saat pemain memberi
 * perintah DETONATE. Jangkauan = blastRange player, 1 damage ke boss.
 */
public class RemoteBomb extends Bomb {

    public RemoteBomb(Player owner, Position position) {
        super(owner, position, owner.getBlastRange(), Double.POSITIVE_INFINITY);
    }

    @Override
    public BombType getType() {
        return BombType.REMOTE;
    }

    @Override
    public char getSymbol() {
        return '&';
    }
}
