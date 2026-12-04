package com.nangorblast.controller.command;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.event.EventBus;
import com.nangorblast.model.event.GameEvent;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/**
 * Peta tombol → command untuk satu pemain. Ada dua jenis tombol:
 * tombol karakter (huruf, misalnya W) dan {@link SpecialKey} (misalnya panah atas).
 *
 * Default: gerak bisa dengan WASD maupun tombol panah. Untuk B04 (dua pemain di satu keyboard),
 * pakai {@link #wasd} untuk pemain 1 dan {@link #arrows} untuk pemain 2 supaya tombolnya tidak bentrok.
 * Tombol bomb dipasang lewat {@link #bindBombKeys(BombManager)}: B pasang, N/E/R pilih
 * Normal/Pumped/Remote, Q detonate.
 */
public class KeyBindings {

    private final Map<Character, PlayerCommand> charBindings = new HashMap<>();
    private final Map<SpecialKey, PlayerCommand> specialBindings = new EnumMap<>(SpecialKey.class);
    private final EventBus<GameEvent> bus;

    public KeyBindings(EventBus<GameEvent> bus) {
        this.bus = bus;
    }

    /** Gerak dengan WASD dan tombol panah (satu pemain). */
    public static KeyBindings defaults(PlayerController controller, EventBus<GameEvent> bus) {
        return wasd(controller, bus).bindArrows(controller);
    }

    /** Gerak hanya dengan WASD. */
    public static KeyBindings wasd(PlayerController controller, EventBus<GameEvent> bus) {
        return new KeyBindings(bus)
                .bind('w', new MoveCommand(controller, Direction.UP))
                .bind('a', new MoveCommand(controller, Direction.LEFT))
                .bind('s', new MoveCommand(controller, Direction.DOWN))
                .bind('d', new MoveCommand(controller, Direction.RIGHT));
    }

    /** Gerak hanya dengan tombol panah. */
    public static KeyBindings arrows(PlayerController controller, EventBus<GameEvent> bus) {
        return new KeyBindings(bus).bindArrows(controller);
    }

    /**
     * Tambahkan tombol bomb: B pasang bomb (F02.3.1), N/E/R pilih Normal/Pumped/Remote
     * (F02.3.2), Q detonate Remote Bomb (F02.3.3).
     */
    public KeyBindings bindBombKeys(BombManager bombs) {
        return bind('b', new PlaceBombCommand(bombs))
                .bind('n', new SelectBombTypeCommand(bombs, BombType.NORMAL))
                .bind('e', new SelectBombTypeCommand(bombs, BombType.PUMPED))
                .bind('r', new SelectBombTypeCommand(bombs, BombType.REMOTE))
                .bind('q', new DetonateRemoteCommand(bombs));
    }

    private KeyBindings bindArrows(PlayerController controller) {
        return bind(SpecialKey.ARROW_UP, new MoveCommand(controller, Direction.UP))
                .bind(SpecialKey.ARROW_LEFT, new MoveCommand(controller, Direction.LEFT))
                .bind(SpecialKey.ARROW_DOWN, new MoveCommand(controller, Direction.DOWN))
                .bind(SpecialKey.ARROW_RIGHT, new MoveCommand(controller, Direction.RIGHT));
    }

    /** Petakan tombol karakter (huruf besar/kecil dianggap sama). */
    public KeyBindings bind(char key, PlayerCommand command) {
        charBindings.put(Character.toLowerCase(key), command);
        return this;
    }

    /** Petakan tombol non-karakter (overloading method bind). */
    public KeyBindings bind(SpecialKey key, PlayerCommand command) {
        specialBindings.put(key, command);
        return this;
    }

    public Optional<PlayerCommand> forKey(char key) {
        return Optional.ofNullable(charBindings.get(Character.toLowerCase(key)));
    }

    public Optional<PlayerCommand> forKey(SpecialKey key) {
        return Optional.ofNullable(specialBindings.get(key));
    }

    /**
     * Jalankan aksi untuk tombol karakter yang ditekan.
     * @return false bila tombol tidak dipetakan ke aksi pemain
     */
    public boolean handle(char key, Player player) {
        return run(forKey(key), player);
    }

    /**
     * Jalankan aksi untuk tombol non-karakter (misalnya panah) yang ditekan.
     * @return false bila tombol tidak dipetakan ke aksi pemain
     */
    public boolean handle(SpecialKey key, Player player) {
        return run(forKey(key), player);
    }

    /** Aksi yang gagal dikirim sebagai event ActionFailed supaya view bisa menampilkan pesannya. */
    private boolean run(Optional<PlayerCommand> command, Player player) {
        if (command.isEmpty()) {
            return false;
        }
        try {
            command.get().execute(player);
        } catch (GameActionException e) {
            bus.publish(new GameEvent.ActionFailed(player, e.getMessage()));
        }
        return true;
    }

    public Map<Character, PlayerCommand> characterBindings() {
        return Collections.unmodifiableMap(charBindings);
    }

    public Map<SpecialKey, PlayerCommand> specialBindings() {
        return Collections.unmodifiableMap(specialBindings);
    }
}
