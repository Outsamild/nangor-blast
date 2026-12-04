package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyConstants.MAX_PATH_SEARCH;
import static com.nangorblast.model.enemy.EnemyConstants.NORMAL_ENEMY_HEALTH;
import static com.nangorblast.model.enemy.EnemyConstants.NORMAL_ENEMY_SCORE;
import static com.nangorblast.model.enemy.EnemyConstants.NORMAL_ENEMY_SPEED;

import java.util.List;

import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.common.Position;

/**
 * F05.2: musuh biasa (1 nyawa, 100 skor) yang berjalan di jalur patrol.
 *
 * Template Method: {@link #update(double, EnemyContext)} mengatur kapan musuh boleh melangkah
 * (sesuai kecepatan, F05.1 speed), sedangkan subclass hanya menentukan KE MANA lewat
 * {@link #chooseNextStep(EnemyContext)}. PatrolEnemy selalu patrol; ChaseEnemy bisa mengejar.
 */
public abstract class NormalEnemy extends Enemy {
    protected final List<Position> patrolPath;
    protected int pathIndex;
    /** true = berjalan ke arah akhir list, false = ke arah awal (bolak-balik). */
    private boolean forward = true;
    /** Waktu yang sudah berlalu sejak langkah terakhir. */
    private double stepTimer;

    /** Musuh mulai di tile pertama jalur. */
    public NormalEnemy(List<Position> patrolPath, int health, int scoreValue) {
        this(patrolPath, firstOf(patrolPath), health, scoreValue);
    }

    /** Musuh mulai di {@code start} (spawn), yang berada di tengah jalur patrol. */
    public NormalEnemy(List<Position> patrolPath, Position start, int health, int scoreValue) {
        super(start, health, scoreValue, NORMAL_ENEMY_SPEED);
        this.patrolPath = List.copyOf(patrolPath);
        this.pathIndex = Math.max(0, this.patrolPath.indexOf(start));
    }

    /** Nilai standar F05.2: health 1, skor 100. */
    protected NormalEnemy(List<Position> patrolPath, Position start) {
        this(patrolPath, start, NORMAL_ENEMY_HEALTH, NORMAL_ENEMY_SCORE);
    }

    private static Position firstOf(List<Position> path) {
        return path != null && !path.isEmpty() ? path.get(0) : new Position(0, 0);
    }

    @Override
    public final void update(double delta, EnemyContext context) {
        if (!active || speed <= 0) {
            return;
        }
        stepTimer += delta;
        if (stepTimer + GameConstants.TIME_EPSILON < 1.0 / speed) {
            return;
        }
        stepTimer = 0;
        Position next = chooseNextStep(context);
        if (next != null && context.isFreeFor(this, next)) {
            position = next;
            int idx = patrolPath.indexOf(next);
            if (idx >= 0) {
                pathIndex = idx;
            }
        }
    }

    /** @return tile tetangga yang ingin dimasuki, atau null untuk diam di tempat */
    protected abstract Position chooseNextStep(EnemyContext context);

    /**
     * Langkah patrol: bolak-balik di jalur. Bila sedang di luar jalur (habis mengejar),
     * kembali dulu ke tile jalur terdekat (F05.2 poin 5).
     */
    protected Position nextPatrolStep(EnemyContext context) {
        if (patrolPath.size() <= 1 && patrolPath.contains(position)) {
            return null;
        }
        int idx = patrolPath.indexOf(position);
        if (idx < 0) {
            return PathFinder.firstStepToward(this, position, patrolPath::contains, context,
                    MAX_PATH_SEARCH * 2);
        }
        int nextIdx = idx + (forward ? 1 : -1);
        if (nextIdx < 0 || nextIdx >= patrolPath.size()) {
            forward = !forward;
            nextIdx = idx + (forward ? 1 : -1);
        }
        Position target = patrolPath.get(nextIdx);
        if (!context.isFreeFor(this, target)) {
            forward = !forward; // terhalang (bomb, musuh lain): balik arah, coba lagi langkah berikutnya
            return null;
        }
        return target;
    }

    public List<Position> getPatrolPath() {
        return patrolPath;
    }
}
