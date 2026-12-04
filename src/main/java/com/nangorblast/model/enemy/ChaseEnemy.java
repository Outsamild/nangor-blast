package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyConstants.MAX_PATH_SEARCH;

import java.util.List;

import com.nangorblast.model.common.Position;

/**
 * F05.2 poin 2-5: punya dua kondisi, PATROL dan CHASE.
 * CHASE ketika ada player dalam jarak deteksi (3 tile Manhattan), lalu bergerak mendekatinya
 * lewat jalur terpendek. Kembali PATROL (dan pulang ke jalurnya) ketika player menjauh.
 */
public class ChaseEnemy extends NormalEnemy {
    public static final int DETECTION_RANGE = EnemyConstants.DETECTION_RANGE;

    public enum ChaseMode { PATROL, CHASE }

    private ChaseMode mode = ChaseMode.PATROL;

    public ChaseEnemy(List<Position> patrolPath, Position start) {
        super(patrolPath, start);
    }

    public ChaseEnemy(List<Position> patrolPath) {
        this(patrolPath, patrolPath.get(0));
    }

    @Override
    protected Position chooseNextStep(EnemyContext context) {
        Position target = nearestPlayerInRange(context);
        if (target == null) {
            mode = ChaseMode.PATROL;
            return nextPatrolStep(context);
        }
        mode = ChaseMode.CHASE;
        return PathFinder.firstStepToward(this, position, target::equals, context, MAX_PATH_SEARCH);
    }

    private Position nearestPlayerInRange(EnemyContext context) {
        Position best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Position p : context.getPlayerPositions()) {
            int d = PathFinder.manhattan(position, p);
            if (d <= DETECTION_RANGE && d < bestDistance) {
                best = p;
                bestDistance = d;
            }
        }
        return best;
    }

    public ChaseMode getMode() {
        return mode;
    }

    @Override
    public char getSymbol() {
        return 'E';
    }
}
