package com.nangorblast.block;

import com.nangorblast.common.Position;
import com.nangorblast.common.BombType;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return false;
    }
}
