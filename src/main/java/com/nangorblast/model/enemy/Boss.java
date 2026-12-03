package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyConstants.BOSS_ARENA_RADIUS;
import static com.nangorblast.model.enemy.EnemyConstants.BOSS_COOLDOWN_SECONDS;
import static com.nangorblast.model.enemy.EnemyConstants.BOSS_FIRST_ATTACK_DELAY;
import static com.nangorblast.model.enemy.EnemyConstants.BOSS_IDLE_RECHECK_SECONDS;
import static com.nangorblast.model.enemy.EnemyConstants.BOSS_VULNERABLE_SECONDS;
import static com.nangorblast.model.enemy.EnemyConstants.BOSS_WARNING_SECONDS;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import com.nangorblast.model.common.DamageSourceIds;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.GameConstants;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

/**
 * F05.3: Boss Enemy. Menjalankan siklus serangan F05.3.1:
 *
 * <pre>
 * MENUNGGU --(ada player di arena)--> WARNING (1 dtk, area tanda '!')
 *          --> MENYERANG (durasi pola)  --> COOLDOWN (5 dtk; rentan 4 dtk pertama bila
 *              polanya membuat rentan) --> kembali memilih serangan
 * </pre>
 *
 * Pola serangan disimpan sebagai daftar {@link AttackPattern} (Strategy pattern), jadi Boss
 * yang sama bisa dipakai untuk boss lain hanya dengan daftar pola yang berbeda.
 * Boss tidak berpindah tile (disepakati tim), hanya memutar arah hadap ke player.
 */
public abstract class Boss extends Enemy {

    /** Kondisi siklus serangan (State). */
    public enum AttackState { WAITING, WARNING, ATTACKING, COOLDOWN }

    protected int currentPhase = 1;
    protected boolean vulnerable = false;
    protected double vulnerableTime = 0.0;
    protected List<AttackPattern> patterns;

    /** F05.3.1 atribut direction: arah hadap, menentukan arah serangan. */
    private Direction direction = Direction.DOWN;
    /** F05.3.1 atribut attackCooldown: sisa waktu sebelum boss boleh menyerang lagi. */
    private double attackCooldown = BOSS_FIRST_ATTACK_DELAY;
    private AttackState state = AttackState.WAITING;
    private AttackPattern currentPattern;
    private AttackPattern lastPattern;
    private Set<Position> attackArea = Collections.emptySet();
    private double stateTimer;
    private long attackSourceId;
    private Random random = new Random();

    public Boss(Position position, int maxHealth, int scoreValue, List<AttackPattern> patterns) {
        super(position, maxHealth, scoreValue);
        this.patterns = patterns;
    }

    /** Untuk test: pilihan serangan acak yang selalu sama. */
    public void setRandom(Random random) {
        this.random = random;
    }

    // ================= serangan =================

    @Override
    public void update(double delta, EnemyContext context) {
        if (!active) {
            return;
        }
        tickVulnerability(delta);
        switch (state) {
            case WAITING, COOLDOWN -> {
                attackCooldown -= delta;
                if (attackCooldown <= GameConstants.TIME_EPSILON) {
                    tryStartWarning(context);
                }
            }
            case WARNING -> {
                stateTimer -= delta;
                if (stateTimer <= GameConstants.TIME_EPSILON) {
                    state = AttackState.ATTACKING;
                    stateTimer = currentPattern.getDuration(currentPhase);
                    attackSourceId = DamageSourceIds.next(); // satu aktivasi = satu sourceId
                }
            }
            case ATTACKING -> {
                stateTimer -= delta;
                if (stateTimer <= GameConstants.TIME_EPSILON) {
                    finishAttack();
                }
            }
        }
    }

    private void tickVulnerability(double delta) {
        if (vulnerable) {
            vulnerableTime -= delta;
            if (vulnerableTime <= GameConstants.TIME_EPSILON) {
                vulnerable = false;
                vulnerableTime = 0;
            }
        }
    }

    /** F05.3.1 poin 1-5: pilih pola, hadap ke player, kunci area serangan, mulai Warning. */
    private void tryStartWarning(EnemyContext context) {
        Position target = nearestPlayerInArena(context.getPlayerPositions());
        if (target == null) {
            state = AttackState.WAITING;
            attackCooldown = BOSS_IDLE_RECHECK_SECONDS;
            return;
        }
        GameMap map = context.getMap();
        direction = BossAttacks.facing(position, target, direction);
        AttackPattern chosen = choosePattern(target, map);
        if (chosen == null) {
            state = AttackState.WAITING;
            attackCooldown = BOSS_IDLE_RECHECK_SECONDS;
            return;
        }
        currentPattern = chosen;
        attackArea = chosen.computeArea(this, target, map, currentPhase, random).stream()
                .filter(this::isInArena)
                .collect(Collectors.toUnmodifiableSet());
        state = AttackState.WARNING;
        stateTimer = BOSS_WARNING_SECONDS;
    }

    /** F05.3.1 poin 2-3: acak dari pola yang bisa dipakai, tidak sama dua kali berturut-turut. */
    protected AttackPattern choosePattern(Position target, GameMap map) {
        List<AttackPattern> usable = new ArrayList<>();
        for (AttackPattern p : patterns) {
            if (p.isUsable(this, target, map, currentPhase)) {
                usable.add(p);
            }
        }
        if (usable.size() > 1) {
            usable.remove(lastPattern);
        }
        return usable.isEmpty() ? null : usable.get(random.nextInt(usable.size()));
    }

    /** F05.3.1 poin 7 + Aturan Umum poin 4: cooldown 5 detik, rentan 4 detik pertama. */
    private void finishAttack() {
        if (currentPattern.makesBossVulnerable()) {
            vulnerable = true;
            vulnerableTime = BOSS_VULNERABLE_SECONDS;
        }
        lastPattern = currentPattern;
        currentPattern = null;
        attackArea = Collections.emptySet();
        state = AttackState.COOLDOWN;
        attackCooldown = BOSS_COOLDOWN_SECONDS;
    }

    private Position nearestPlayerInArena(List<Position> players) {
        Position best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Position p : players) {
            int d = PathFinder.manhattan(position, p);
            if (isInArena(p) && d < bestDistance) {
                best = p;
                bestDistance = d;
            }
        }
        return best;
    }

    /** Arena pertarungan: kotak sejauh BOSS_ARENA_RADIUS tile dari boss. */
    public boolean isInArena(Position p) {
        return Math.abs(p.getX() - position.getX()) <= BOSS_ARENA_RADIUS
                && Math.abs(p.getY() - position.getY()) <= BOSS_ARENA_RADIUS;
    }

    // ================= damage & fase =================

    /** Boss hanya terluka saat rentan (Aturan Umum poin 4-5); damage dari jenis bomb. */
    @Override
    public boolean takeDamage(int amount, long sourceId) {
        if (!vulnerable) {
            return false;
        }
        boolean damaged = super.takeDamage(amount, sourceId);
        if (damaged && health * 2 <= maxHealth) {
            currentPhase = 2; // Aturan Umum poin 3: fase 2 saat health <= setengah
        }
        return damaged;
    }

    // ================= getter =================

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public char getSymbol() {
        return 'B';
    }

    protected Random getRandom() {
        return random;
    }

    public int getCurrentPhase() { return currentPhase; }
    @Override
    public boolean isVulnerable() { return vulnerable; }
    public double getVulnerableTime() { return vulnerableTime; }
    public Direction getDirection() { return direction; }
    public double getAttackCooldown() { return attackCooldown; }
    public AttackState getAttackState() { return state; }
    public AttackPattern getCurrentPattern() { return currentPattern; }
    public List<AttackPattern> getPatterns() { return Collections.unmodifiableList(patterns); }

    /** Tile bertanda '!' (sedang Warning), kosong bila tidak sedang Warning. */
    @Override
    public Set<Position> getWarningArea() {
        return state == AttackState.WARNING ? attackArea : Collections.emptySet();
    }

    /** Tile yang sedang melukai player, kosong bila serangan tidak aktif. */
    public Set<Position> getActiveAttackArea() {
        return state == AttackState.ATTACKING ? attackArea : Collections.emptySet();
    }

    @Override
    public Set<Position> getAttackArea() {
        return getActiveAttackArea();
    }

    /** sourceId serangan yang sedang aktif (satu aktivasi melukai paling banyak sekali). */
    @Override
    public long getAttackSourceId() {
        return attackSourceId;
    }
}
