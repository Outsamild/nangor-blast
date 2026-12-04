package com.nangorblast.model.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ScoreBoardTest {

    @Test
    void startsAtZero() {
        ScoreBoard s = new ScoreBoard();
        assertEquals(0, s.getScore());
    }

    @Test
    void normalEnemyGivesHundred() {
        ScoreBoard s = new ScoreBoard();
        s.addNormalEnemyKill();
        assertEquals(100, s.getScore());
    }

    @Test
    void bossGivesFiveHundred() {
        ScoreBoard s = new ScoreBoard();
        s.addBossKill();
        assertEquals(500, s.getScore());
    }

    @Test
    void cerberusAndAltairGiveTwoFiftyEach() {
        ScoreBoard s = new ScoreBoard();
        s.addDualBossKill();
        assertEquals(250, s.getScore());
        s.addDualBossKill();
        assertEquals(500, s.getScore());
    }

    @Test
    void winBonusCountsLivesAndTime() {
        ScoreBoard s = new ScoreBoard();
        s.addWinBonus(2, 120);          // 2*100 + 120*10 = 1400
        assertEquals(1400, s.getScore());
    }

    @Test
    void scoresAccumulate() {
        ScoreBoard s = new ScoreBoard();
        s.addNormalEnemyKill();         // 100
        s.addBossKill();                // 600
        s.addWinBonus(2, 120);          // 2000
        assertEquals(2000, s.getScore());
    }

    @Test
    void resetBringsScoreBackToZero() {
        ScoreBoard s = new ScoreBoard();
        s.addBossKill();
        s.reset();
        assertEquals(0, s.getScore());
    }
}