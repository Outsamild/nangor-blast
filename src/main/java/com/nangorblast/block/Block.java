package com.nangorblast.block;

import com.nangorblast.common.Position;
import com.nangorblast.common.BombType;

public abstract class Block {
    private final Position position;
    private boolean active;

    protected Block(Position position) {
        this.position = position;
        this.active = true;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    public abstract boolean canBeDestroyedBy(BombType type);

    public boolean hitBy(BombType type) {
        if (!active) {
            return false;
        }
        if (canBeDestroyedBy(type)) {
            active = false;
            return true;
        }
        return false;
    }
}
