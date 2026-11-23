package com.nangorblast.model.block;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.BombType;

public class DestructibleBlock extends Block {
    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return true;
    }

    @Override
    public boolean canDropPowerUp() {
        return true;
}
}
