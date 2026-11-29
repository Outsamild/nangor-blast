package com.nangorblast.model.bomb;

import static com.nangorblast.model.common.GameConstants.PUMPED_BOSS_DAMAGE;
import static com.nangorblast.model.common.GameConstants.PUMPED_EXTRA_RANGE;
import static com.nangorblast.model.common.GameConstants.PUMPED_FUSE_SECONDS;
import static com.nangorblast.model.common.GameConstants.PUMPED_MAX_RANGE;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;

/**
 * F02.2.2: meledak 4,5 detik setelah dipasang, jangkauan 2 tile lebih jauh dari Normal Bomb
 * (maksimal 7), dan 2 damage ke boss. Kemampuan menghancurkan Reinforced Block diatur oleh
 * ReinforcedBlock.canBeDestroyedBy(BombType.PUMPED).
 */
public class PumpedBomb extends Bomb {

    public PumpedBomb(Player owner, Position position) {
        super(owner, position,
                Math.min(owner.getBlastRange() + PUMPED_EXTRA_RANGE, PUMPED_MAX_RANGE),
                PUMPED_FUSE_SECONDS);
    }

    @Override
    public BombType getType() {
        return BombType.PUMPED;
    }

    @Override
    public char getSymbol() {
        return 'O';
    }

    @Override
    public int getBossDamage() {
        return PUMPED_BOSS_DAMAGE;
    }
}
