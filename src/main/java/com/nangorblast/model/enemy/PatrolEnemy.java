package com.nangorblast.model.enemy;

import java.util.List;

import com.nangorblast.model.common.Position;

/** F05.2 poin 1: selalu mengikuti jalur patrol. */
public class PatrolEnemy extends NormalEnemy {

    public PatrolEnemy(List<Position> patrolPath, Position start) {
        super(patrolPath, start);
    }

    public PatrolEnemy(List<Position> patrolPath) {
        this(patrolPath, patrolPath.get(0));
    }

    @Override
    protected Position chooseNextStep(EnemyContext context) {
        return nextPatrolStep(context);
    }
}
