package com.nangorblast.model.enemy;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.map.GameMap;
import java.util.List;

public abstract class NormalEnemy extends Enemy {
    protected List<Position> patrolPath;
    protected int pathIndex;

    public NormalEnemy(List<Position> patrolPath, int health, int scoreValue) {
        super(patrolPath != null && !patrolPath.isEmpty() ? patrolPath.get(0) : new Position(0, 0), health, scoreValue);
        this.patrolPath = patrolPath;
        this.pathIndex = 0;
    }

    protected Position nextPatrolStep(GameMap map) {
        if (patrolPath == null || patrolPath.isEmpty()) return position;
        pathIndex = (pathIndex + 1) % patrolPath.size();
        return patrolPath.get(pathIndex);
    }
}