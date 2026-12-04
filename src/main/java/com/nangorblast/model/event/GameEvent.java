package com.nangorblast.model.event;

import com.nangorblast.model.bomb.Bomb;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.explosion.Explosion;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.powerup.PowerUpType;

/**
 * Event dari modul Player, Bomb, dan Explosion. Modul lain (Game Flow, Score, View) cukup subscribe ke
 * {@link EventBus}, tanpa dipanggil langsung oleh kode player (Observer pattern).
 *
 * Setiap jenis event adalah static nested class di dalam interface ini (kelas yang
 * dideklarasikan di dalam interface otomatis public static), sehingga semua event
 * terkelompok di satu tempat.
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

    /** F02.3.2: jenis bomb yang dipilih berubah (view menampilkannya, F02.3 poin 3). */
    final class BombTypeSelected implements GameEvent {
        private final Player player;
        private final BombType type;

        public BombTypeSelected(Player player, BombType type) {
            this.player = player;
            this.type = type;
        }

        public Player getPlayer() { return player; }
        public BombType getType() { return type; }
    }

    /** F02.3.1: bomb dipasang. */
    final class BombPlaced implements GameEvent {
        private final Player player;
        private final Bomb bomb;

        public BombPlaced(Player player, Bomb bomb) {
            this.player = player;
            this.bomb = bomb;
        }

        public Player getPlayer() { return player; }
        public Bomb getBomb() { return bomb; }
    }

    /** Bomb meledak (fuse habis, DETONATE, atau terkena ledakan lain). */
    final class BombDetonated implements GameEvent {
        private final Bomb bomb;

        public BombDetonated(Bomb bomb) {
            this.bomb = bomb;
        }

        public Bomb getBomb() { return bomb; }
    }

    /** F03: ledakan muncul. */
    final class ExplosionStarted implements GameEvent {
        private final Explosion explosion;

        public ExplosionStarted(Explosion explosion) {
            this.explosion = explosion;
        }

        public Explosion getExplosion() { return explosion; }
    }

    /** F03: api ledakan padam setelah 0,5 detik. */
    final class ExplosionEnded implements GameEvent {
        private final Explosion explosion;

        public ExplosionEnded(Explosion explosion) {
            this.explosion = explosion;
        }

        public Explosion getExplosion() { return explosion; }
    }

    /** F03: block hancur oleh ledakan. */
    final class BlockDestroyed implements GameEvent {
        private final Position at;
        private final BombType cause;

        public BlockDestroyed(Position at, BombType cause) {
            this.at = at;
            this.cause = cause;
        }

        public Position getAt() { return at; }
        public BombType getCause() { return cause; }
    }

    /** F03: Normal Enemy atau Boss kalah karena ledakan; Score menambah enemy.getScoreValue(). */
    final class EnemyDefeated implements GameEvent {
        private final Enemy enemy;
        private final Player byPlayer;

        public EnemyDefeated(Enemy enemy, Player byPlayer) {
            this.enemy = enemy;
            this.byPlayer = byPlayer;
        }

        public Enemy getEnemy() { return enemy; }
        public Player getByPlayer() { return byPlayer; }
    }

    /** B02: bomb ditendang dan mulai meluncur. */
    final class BombKicked implements GameEvent {
        private final Player player;
        private final Bomb bomb;
        private final Direction direction;

        public BombKicked(Player player, Bomb bomb, Direction direction) {
            this.player = player;
            this.bomb = bomb;
            this.direction = direction;
        }

        public Player getPlayer() { return player; }
        public Bomb getBomb() { return bomb; }
        public Direction getDirection() { return direction; }
    }
}
