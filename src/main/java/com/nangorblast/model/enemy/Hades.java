package com.nangorblast.model.enemy;

import java.util.List;

import com.nangorblast.model.common.Position;

import com.nangorblast.model.map.GameMap;

/**
 * F05.3.4: Boss Red Mountain. 8 health, 500 skor; empat pola serangan.
 * Rentan setelah Heavy Punch dan Spin Attack (diatur oleh makesBossVulnerable tiap pola).
 */
public class Hades extends Boss {
    private final SpinAttack spin;
    private int attacksSinceSpin = 0;   // serangan lain sejak spin terakhir
    private int spinAfter = 1;          // spin setelah 1 atau 2 serangan

    public Hades(Position position) {
        this(position, new SpinAttack());
    }

    private Hades(Position position, SpinAttack spin) {
        super(position, EnemyConstants.BOSS_HEALTH, EnemyConstants.BOSS_SCORE,
                List.of(new HeavyPunch(), spin, new BeamAttack(), new GroundSlam()));
        this.spin = spin;
    }

    @Override
    protected AttackPattern choosePattern(Position target, GameMap map) {
        AttackPattern chosen;
        if (attacksSinceSpin >= spinAfter) {
            chosen = spin;                          // paksa spin
        } else {
            chosen = super.choosePattern(target, map);
        }
        if (chosen == spin) {
            attacksSinceSpin = 0;                // reset hitungan
            spinAfter = 1 + getRandom().nextInt(2);  // acak lagi: 1 atau 2
        } else if (chosen != null) {
            attacksSinceSpin++;
        }
        return chosen;
    }
}