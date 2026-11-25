package com.nangorblast.model.enemy;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import java.util.List;

public class ChaseEnemy extends NormalEnemy {
    public static final int DETECTION_RANGE = 3;
    private enum ChaseMode { PATROL, CHASE }
    private ChaseMode mode = ChaseMode.PATROL;

    public ChaseEnemy(List<Position> patrolPath) {
        super(patrolPath, 1, 100);
    }

    @Override
    public void update(double delta, GameMap map) {
        if (!active) return;
        // Logika sederhana pergerakan patroli / kejar player
        position = nextPatrolStep(map);
    }
}