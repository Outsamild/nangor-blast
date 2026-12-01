package com.nangorblast.model.enemy;

import static com.nangorblast.model.enemy.EnemyTestKit.at;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;

class HadesTest {

    // Arena terbuka 12 x 8, Hades di tengah (6, 4)
    private static final String[] ARENA = {
            "##############",
            "#P...........#",
            "#............#",
            "#............#",
            "#.....B......#",
            "#............#",
            "#............#",
            "#...........X#",
            "#D...........#",
            "##############"};

    private GameMap map;
    private Hades hades;
    private EnemyTestKit.FakeContext ctx;

    @BeforeEach
    void setUp() throws Exception {
        map = EnemyTestKit.map(ARENA);
        hades = new Hades(at(6, 4));
        hades.setRandom(new Random(3));
        ctx = new EnemyTestKit.FakeContext(map);
    }

    /** Majukan waktu sedikit demi sedikit, seperti game loop. */
    private void run(double seconds) {
        for (double t = 0; t < seconds - 1e-9; t += 0.05) {
            hades.update(0.05, ctx);
        }
    }

    @Test
    void waitsWhenNoPlayerInArena() {
        ctx.players.add(at(1, 1));                 // 5 tile dari Hades: di luar arena
        run(EnemyConstants.BOSS_FIRST_ATTACK_DELAY + 1);
        assertEquals(Boss.AttackState.WAITING, hades.getAttackState());
    }

    @Test
    void warnsForOneSecondThenAttacksSameArea() {
        ctx.players.add(at(6, 6));                 // dua tile di bawah Hades
        run(EnemyConstants.BOSS_FIRST_ATTACK_DELAY + 0.05);
        assertEquals(Boss.AttackState.WARNING, hades.getAttackState());
        Set<Position> warned = Set.copyOf(hades.getWarningArea());
        assertFalse(warned.isEmpty());
        assertTrue(hades.getActiveAttackArea().isEmpty(), "belum aktif selama Warning");

        ctx.players.set(0, at(2, 2));              // player pindah: area tidak berubah (F05.3.1 poin 5)
        run(1.0);
        assertEquals(Boss.AttackState.ATTACKING, hades.getAttackState());
        assertEquals(warned, hades.getActiveAttackArea());
    }

    @Test
    void facesThePlayerWhenWarningStarts() {
        ctx.players.add(at(9, 4));                 // di kanan
        run(EnemyConstants.BOSS_FIRST_ATTACK_DELAY + 0.05);
        assertEquals(Direction.RIGHT, hades.getDirection());
    }

    @Test
    void isInvulnerableUntilHeavyPunchOrSpinFinishes() {
        assertFalse(hades.takeDamage(1, 1));
        assertEquals(8, hades.getHealth());

        ctx.players.add(at(7, 4));                 // tepat di samping: Heavy Punch/Spin/Ground Slam/Beam
        boolean becameVulnerable = false;
        for (int i = 0; i < 4 && !becameVulnerable; i++) {
            run(EnemyConstants.BOSS_COOLDOWN_SECONDS + 3);
            becameVulnerable = hades.isVulnerable();
        }
        assertTrue(becameVulnerable, "rentan setelah Heavy Punch atau Spin Attack");
        assertTrue(hades.takeDamage(2, 2));
        assertEquals(6, hades.getHealth());
    }

    @Test
    void vulnerabilityLastsFourSeconds() {
        ctx.players.add(at(30, 30));               // tidak ada yang diserang lagi
        hades.vulnerable = true;
        hades.vulnerableTime = EnemyConstants.BOSS_VULNERABLE_SECONDS;
        run(3.9);
        assertTrue(hades.isVulnerable());
        run(0.2);
        assertFalse(hades.isVulnerable());
    }

    @Test
    void entersPhaseTwoAtHalfHealth() {
        hades.vulnerable = true;
        hades.vulnerableTime = 10;
        hades.takeDamage(2, 1);
        hades.takeDamage(1, 2);
        assertEquals(1, hades.getCurrentPhase());
        hades.takeDamage(1, 3);                    // health 4 = setengah dari 8
        assertEquals(2, hades.getCurrentPhase());
    }

    @Test
    void phaseTwoSpinHasRadiusTwo() {
        Set<Position> phase1 = new SpinAttack().computeArea(hades, at(7, 4), map, 1, new Random());
        Set<Position> phase2 = new SpinAttack().computeArea(hades, at(7, 4), map, 2, new Random());
        assertEquals(8, phase1.size());
        assertEquals(24, phase2.size());
    }

    @Test
    void heavyPunchIsThreeTilesAndTShapedInPhaseTwo() {
        ctx.players.add(at(6, 7));
        run(EnemyConstants.BOSS_FIRST_ATTACK_DELAY + 0.05); // menghadap ke bawah
        assertEquals(Direction.DOWN, hades.getDirection());
        Set<Position> p1 = new HeavyPunch().computeArea(hades, at(6, 7), map, 1, new Random());
        Set<Position> p2 = new HeavyPunch().computeArea(hades, at(6, 7), map, 2, new Random());
        assertEquals(Set.of(at(6, 5), at(6, 6), at(6, 7)), p1);
        assertEquals(5, p2.size());
        assertTrue(p2.contains(at(5, 7)) && p2.contains(at(7, 7)));
    }

    @Test
    void attacksStopAtBlocks() throws Exception {
        GameMap walled = EnemyTestKit.map(
                "##############",
                "#P...........#",
                "#............#",
                "#............#",
                "#.....B.#....#",
                "#............#",
                "#............#",
                "#...........X#",
                "#D...........#",
                "##############");
        Hades h = new Hades(at(6, 4));
        Set<Position> beam = new BeamAttack().computeArea(h, at(10, 4), walled, 1, new Random());
        assertFalse(beam.contains(at(8, 4)), "block tidak ikut terkena");
        assertTrue(beam.contains(at(10, 4)));
        assertFalse(beam.contains(at(7, 4)), "sinar berhenti di block");
    }

    @Test
    void neverRepeatsSamePatternTwiceInARowWhenOthersAreUsable() {
        ctx.players.add(at(7, 4));
        String last = null;
        for (int i = 0; i < 6; i++) {
            run(i == 0 ? EnemyConstants.BOSS_FIRST_ATTACK_DELAY + 0.05 : 0.05);
            while (hades.getAttackState() != Boss.AttackState.WARNING) {
                run(0.05);
            }
            String name = hades.getCurrentPattern().getName();
            assertNotEquals(last, name);
            last = name;
            while (hades.getAttackState() != Boss.AttackState.COOLDOWN) {
                run(0.05);
            }
        }
    }
}
