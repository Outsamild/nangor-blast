package com.nangorblast.model.block;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.BombType;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return false;
    }
}
