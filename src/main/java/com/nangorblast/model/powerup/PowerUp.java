package com.nangorblast.model.powerup;

import com.nangorblast.model.common.Position;

/** Item Power-Up di map (F06.1). */
public class PowerUp {
    private final Position position;
    private final PowerUpType type;
    private boolean active;

    public PowerUp(Position position, PowerUpType type) {
        this.position = position;
        this.type = type;
        this.active = true;          // baru muncul = masih tersedia
    }

    /**
     * Diambil oleh penerima (F06.3 aturan 1-2).
     * @return true bila efek berhasil diterapkan, false bila sudah diambil sebelumnya
     */
    public boolean collect(PowerUpReceiver receiver) {
        if (!active) {
            return false;
        }
        type.applyTo(receiver);
        active = false;
        return true;
    }

    public Position getPosition() {
        return position;
    }

    public PowerUpType getType() {
        return type;
    }

    public boolean isActive() {          // getter untuk boolean
        return active;
    }

    @Override
    public String toString() {
        return type.getName() + " at " + position + (active ? "" : " (taken)");
    }
}