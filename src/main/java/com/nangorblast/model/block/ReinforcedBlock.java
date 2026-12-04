package com.nangorblast.model.block;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.BombType;

public class ReinforcedBlock extends Block {
    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public boolean canBeDestroyedBy(BombType type) {
        return type == BombType.PUMPED;
    }
    
}
