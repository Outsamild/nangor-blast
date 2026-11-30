package com.nangorblast.model.enemy;

/**
 * Pola serangan boss (pattern Strategy, sesuai class diagram).
 * Tiap serangan Hades (Heavy Punch, Spin Attack, Beam, Ground Slam)
 * nantinya menjadi satu implementasi interface ini.
 */
public interface AttackPattern {
    /** Nama serangan, untuk ditampilkan dan untuk log. */
    String getName();
}
