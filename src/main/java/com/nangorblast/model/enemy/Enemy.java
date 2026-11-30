package com.nangorblast.model.enemy;

import com.nangorblast.model.common.Damageable;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.Updatable;
import com.nangorblast.model.map.GameMap;

public abstract class Enemy implements Damageable, Updatable {
    protected Position position;
    protected int health;
    protected int maxHealth;
    protected int scoreValue;
    protected boolean active;

    public Enemy(Position position, int health, int scoreValue) {
        this.position = position;
        this.health = health;
        this.maxHealth = health;
        this.scoreValue = scoreValue;
        this.active = true;
    }

    public Position getPosition() {
        return position;
    }

    public int getHealth() {
        return health;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isDefeated() {
        return health <= 0;
    }

    @Override
    public boolean takeDamage(int amount, long sourceId) {
        if (!active) return false;
        health -= amount;
        if (health <= 0) {
            health = 0;
            active = false;
        }
        return true;
    }

    /** Dipanggil game loop setiap tick; tiap jenis musuh menentukan geraknya sendiri. */
    public abstract void update(double delta, GameMap map);
}
