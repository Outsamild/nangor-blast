package com.nangorblast.model.enemy;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import java.util.Collections;

public class Hades extends Boss {
    public Hades(Position position) {
        super(position, 8, 500, Collections.emptyList()); // Max Health = 8 (Fase 2 saat health <= 4)
    }

    @Override
    public void update(double delta, GameMap map) {
        if (!active) return;
        if (health <= 4 && currentPhase == 1) {
            currentPhase = 2; // Masuk fase 2
        }
    }

    @Override
    public boolean takeDamage(int amount, long sourceId) {
        if (vulnerable) {
            return super.takeDamage(amount, sourceId);
        }
        return false; // Kebal jika tidak vulnerable
    }
}