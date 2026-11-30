package com.nangorblast.model.bomb;

import java.util.HashMap;
import java.util.Map;

import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Position;
import com.nangorblast.model.player.Player;

/**
 * Factory pattern: satu-satunya tempat yang tahu kelas konkret bomb. BombManager cukup meminta
 * "buatkan bomb jenis X" tanpa tahu ada NormalBomb, PumpedBomb, atau RemoteBomb.
 *
 * Open/Closed Principle: tidak ada rantai if/instanceof. Setiap jenis didaftarkan sebagai
 * pasangan BombType → pembuatnya di sebuah Map, sehingga jenis baru cukup di-register()
 * tanpa mengubah method create().
 */
public class BombFactory {

    /** Cara membuat satu jenis bomb (nested interface). */
    public interface Creator {
        Bomb create(Player owner, Position position);
    }

    private final Map<BombType, Creator> creators = new HashMap<>();

    public BombFactory() {
        register(BombType.NORMAL, NormalBomb::new);
        register(BombType.PUMPED, PumpedBomb::new);
        register(BombType.REMOTE, RemoteBomb::new);
    }

    public final void register(BombType type, Creator creator) {
        creators.put(type, creator);
    }

    public Bomb create(BombType type, Player owner, Position position) {
        Creator creator = creators.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Jenis bomb belum terdaftar: " + type);
        }
        return creator.create(owner, position);
    }
}
