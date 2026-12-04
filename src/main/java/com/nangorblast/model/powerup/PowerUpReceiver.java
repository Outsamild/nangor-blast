package com.nangorblast.model.powerup;

/**
 * Sesuatu yang bisa menerima efek Power-Up (F06.2).
 * Implementasi (Player) bertanggung jawab menjaga batas maksimal.
 */
public interface PowerUpReceiver {
    void addBombCapacity(int amount);      // Bomb Up, maks 3
    void addBlastRange(int amount);        // Fire Up, maks 5
    void addSpeedBonus(double amount);     // Speed Up, +0.5 = 50%, maks 1.0
    void activateRemoteDetonator();        // Remote Detonator
    void addLife(int amount);              // Heart, maks 5
}