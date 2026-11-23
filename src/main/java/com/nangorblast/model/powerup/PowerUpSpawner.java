package com.nangorblast.model.powerup;

import com.nangorblast.model.common.Position;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Menentukan apakah Destructible Block menghasilkan Power-Up (F06.3 aturan 7-8). */
public class PowerUpSpawner {
    public static final double SPAWN_CHANCE = 0.3;     // 30%

    private final Random random;

    /** Untuk test: kirim Random dengan seed tetap. */
    public PowerUpSpawner(Random random) {
        this.random = random;
    }

    /** Untuk game: acak sungguhan. */
    public PowerUpSpawner() {
        this(new Random());
    }

    /**
     * Dipanggil saat Destructible Block di posisi pos hancur.
     * @return Power-Up baru (30%), atau kosong (70%)
     */
    public Optional<PowerUp> trySpawn(Position pos) {
        if (random.nextDouble() >= SPAWN_CHANCE) {
            return Optional.empty();                  // tidak muncul
        }
        List<PowerUpType> types = PowerUpType.values();
        PowerUpType type = types.get(random.nextInt(types.size()));   // aturan 8: pilih tepat satu
        return Optional.of(new PowerUp(pos, type));
    }
}