package com.nangorblast.model.event;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.powerup.PowerUpType;

/**
 * Event dari modul Player. Modul lain (Game Flow, Score, View) cukup subscribe ke
 * {@link EventBus}, tanpa dipanggil langsung oleh kode player (Observer pattern).
 *
 * Setiap jenis event adalah static nested class di dalam interface ini (kelas yang
 * dideklarasikan di dalam interface otomatis public static), sehingga semua event
 * terkelompok di satu tempat. Event Bomb dan Explosion ditambahkan di PR F02/F03.
 */
public interface GameEvent {

    /** Player berpindah tile. */
    final class PlayerMoved implements GameEvent {
        private final Player player;
        private final Position from;
        private final Position to;

        public PlayerMoved(Player player, Position from, Position to) {
            this.player = player;
            this.from = from;
            this.to = to;
        }

        public Player getPlayer() { return player; }
        public Position getFrom() { return from; }
        public Position getTo() { return to; }
    }

    /** Player mengambil Power-Up. */
    final class PowerUpCollected implements GameEvent {
        private final Player player;
        private final PowerUpType type;
        private final Position at;

        public PowerUpCollected(Player player, PowerUpType type, Position at) {
            this.player = player;
            this.type = type;
            this.at = at;
        }

        public Player getPlayer() { return player; }
        public PowerUpType getType() { return type; }
        public Position getAt() { return at; }
    }

    /** Player kehilangan satu nyawa. */
    final class PlayerDamaged implements GameEvent {
        private final Player player;
        private final int livesLeft;

        public PlayerDamaged(Player player, int livesLeft) {
            this.player = player;
            this.livesLeft = livesLeft;
        }

        public Player getPlayer() { return player; }
        public int getLivesLeft() { return livesLeft; }
    }

    /** Player muncul kembali setelah terluka. */
    final class PlayerRespawned implements GameEvent {
        private final Player player;
        private final Position at;

        public PlayerRespawned(Player player, Position at) {
            this.player = player;
            this.at = at;
        }

        public Player getPlayer() { return player; }
        public Position getAt() { return at; }
    }

    /** Nyawa habis: Game Flow pindah ke LOSE (F01.2.2 poin 5). */
    final class PlayerOutOfLives implements GameEvent {
        private final Player player;

        public PlayerOutOfLives(Player player) {
            this.player = player;
        }

        public Player getPlayer() { return player; }
    }

    /** Aksi pemain gagal; view menampilkan pesannya. */
    final class ActionFailed implements GameEvent {
        private final Player player;
        private final String message;

        public ActionFailed(Player player, String message) {
            this.player = player;
            this.message = message;
        }

        public Player getPlayer() { return player; }
        public String getMessage() { return message; }
    }
}
