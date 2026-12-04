package com.nangorblast.model.combat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.enemy.Enemy;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.player.Player;

/**
 * Satu tempat untuk pertanyaan "siapa berdiri di mana": map, enemy, dan player.
 * Dipakai pergerakan dan respawn player (F01), lalu oleh bomb dan ledakan (F02/F03).
 *
 * Koleksi enemy adalah milik inisialisasi game (F00). Supaya aman dibaca dari thread lain,
 * gunakan CopyOnWriteArrayList untuk koleksi tersebut.
 */
public class Arena {

    private final GameMap map;
    private final Collection<? extends Enemy> enemies;
    private final List<Player> players = new CopyOnWriteArrayList<>();

    public Arena(GameMap map, Collection<? extends Enemy> enemies) {
        this.map = map;
        this.enemies = enemies;
    }

    public GameMap getMap() {
        return map;
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    /**
     * Daftar player yang hanya bisa dibaca (information hiding): player baru harus
     * ditambahkan lewat PlayerController.addPlayer supaya listener damage-nya terpasang.
     */
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public boolean hasEnemyAt(Position p) {
        for (Enemy e : enemies) {
            if (e.isActive() && p.equals(e.getPosition())) {
                return true;
            }
        }
        return false;
    }

    /** @param except player yang diabaikan (boleh null) */
    public boolean hasPlayerAt(Position p, Player except) {
        for (Player pl : players) {
            if (pl != except && pl.isAlive() && pl.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    /** Player yang masih hidup di tile p (target ledakan, F03). */
    public List<Player> playersAt(Position p) {
        List<Player> result = new ArrayList<>();
        for (Player pl : players) {
            if (pl.isAlive() && pl.getPosition().equals(p)) {
                result.add(pl);
            }
        }
        return result;
    }

    /** Normal Enemy dan Boss yang masih aktif di tile p (target ledakan, F03). */
    public List<Enemy> enemiesAt(Position p) {
        List<Enemy> result = new ArrayList<>();
        for (Enemy e : enemies) {
            if (e.isActive() && p.equals(e.getPosition())) {
                result.add(e);
            }
        }
        return result;
    }
}
