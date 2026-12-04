package com.nangorblast.model.enemy;

import java.util.List;

import com.nangorblast.model.common.Position;

/**
 * F05.3.4: Boss Red Mountain. 8 health, 500 skor; empat pola serangan.
 * Rentan setelah Heavy Punch dan Spin Attack (diatur oleh makesBossVulnerable tiap pola).
 */
public class Hades extends Boss {

    public Hades(Position position) {
        super(position, EnemyConstants.BOSS_HEALTH, EnemyConstants.BOSS_SCORE,
                List.of(new HeavyPunch(), new SpinAttack(), new BeamAttack(), new GroundSlam()));
    }
}
