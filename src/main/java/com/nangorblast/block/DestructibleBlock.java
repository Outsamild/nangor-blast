package com.nangorblast.block;

import com.nangorblast.common.Position;
import com.nangorblast.common.BombType;

public class DestructibleBlock extends Block {
    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return true;
    }
}
