package com.nangorblast.model.game;

public class ScoreBoard {
    private static final int NORMAL_ENEMY_POINTS = 100;
    private static final int BOSS_POINTS = 500;
    private static final int DUAL_BOSS_POINTS = 250;
    private static final int POINTS_PER_LIFE = 100;
    private static final int POINTS_PER_SECOND = 10;

    private int score = 0;

    public synchronized void addNormalEnemyKill() {
        score += NORMAL_ENEMY_POINTS;
    }

    public synchronized void addBossKill() {
        score += BOSS_POINTS;
    }

    public synchronized void addDualBossKill() {
        score += DUAL_BOSS_POINTS;
    }

    public synchronized void addWinBonus(int livesLeft, int secondsLeft) {
        score += livesLeft * POINTS_PER_LIFE;
        score += secondsLeft * POINTS_PER_SECOND;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized void reset() {
        score = 0;
    }
}