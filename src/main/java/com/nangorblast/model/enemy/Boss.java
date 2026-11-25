package com.nangorblast.model.enemy;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import java.util.List;

public abstract class Boss extends Enemy {
    protected int currentPhase = 1;
    protected boolean vulnerable = false;
    protected double vulnerableTime = 0.0;
    protected List<AttackPattern> patterns;

    public Boss(Position position, int maxHealth, int scoreValue, List<AttackPattern> patterns) {
        super(position, maxHealth, scoreValue);
        this.patterns = patterns;
    }

    public int getCurrentPhase() { return currentPhase; }
    public boolean isVulnerable() { return vulnerable; }
}