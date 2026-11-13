package com.nangorblast.block;

import com.nangorblast.common.Position;
import com.nangorblast.common.BombType;

public class ReinforcedBlock extends Block {
    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return type == BombType.PUMPED;
    }
    
}
