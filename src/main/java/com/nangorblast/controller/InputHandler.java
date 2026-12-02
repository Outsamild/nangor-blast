package com.nangorblast.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.controller.command.DetonateRemoteCommand;
import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.controller.command.PlaceBombCommand;
import com.nangorblast.controller.command.SelectBombTypeCommand;
import com.nangorblast.controller.command.SpecialKey;
import com.nangorblast.model.bomb.BombManager;
import com.nangorblast.model.common.BombType;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;
import com.nangorblast.view.MainMenu;

/**
 * Thread input: membaca keyboard (Lanterna), menerjemahkannya, lalu meneruskan ke menu atau
 * ke KeyBindings (Command pattern, milik modul Player). Tidak pernah menggambar.
 */
public class InputHandler implements Runnable {

    private final Screen screen;
    private final Game game;
    private final MainMenu menu;
    private final AtomicBoolean running;

    private List<KeyBindings> keys = List.of();   // satu pemetaan tombol per pemain (B04)
    private PlayerController keysFor;

    public InputHandler(Screen screen, Game game, MainMenu menu, AtomicBoolean running) {
        this.screen = screen;
        this.game = game;
        this.menu = menu;
        this.running = running;
    }

    @Override
    public void run() {
        try {
            while (running.get()) {
                KeyStroke key = screen.readInput();       // menunggu sampai ada tombol
                if (key == null || key.getKeyType() == KeyType.EOF) {
                    break;
                }
                dispatch(key);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            running.set(false);
        }
    }

    private void dispatch(KeyStroke key) {
        switch (key.getKeyType()) {
            case Character -> onChar(Character.toLowerCase(key.getCharacter()));
            case Enter -> onEnter();
            case Escape -> {
                if (game.getState() == GameState.PLAYING) {
                    game.pause();
                }
            }
            case ArrowUp -> onSpecial(SpecialKey.ARROW_UP);
            case ArrowDown -> onSpecial(SpecialKey.ARROW_DOWN);
            case ArrowLeft -> onSpecial(SpecialKey.ARROW_LEFT);
            case ArrowRight -> onSpecial(SpecialKey.ARROW_RIGHT);
            default -> { }
        }
    }

    // ================= per kondisi permainan =================

    private void onChar(char c) {
        switch (game.getState()) {
            case MENU -> onMenuChar(c);
            case PLAYING -> {
                if (c == 'p') {
                    game.pause();
                } else {
                    handleKey(c);
                }
            }
            case PAUSED -> {
                switch (c) {
                    case 'p' -> game.resume();
                    case 'r' -> restartGame();
                    case 'm' -> game.backToMenu();
                    default -> { }
                }
            }
            case WIN, LOSE -> {
                if (c == 'r') {
                    restartGame();
                } else if (c == 'm') {
                    game.backToMenu();
                }
            }
        }
    }

    private void onSpecial(SpecialKey key) {
        GameState state = game.getState();
        if (state == GameState.PLAYING) {
            handleKey(key);
        } else if (state == GameState.MENU && !menu.isShowingHelp()) {
            if (key == SpecialKey.ARROW_UP) {
                menu.up();
            } else if (key == SpecialKey.ARROW_DOWN) {
                menu.down();
            }
        }
    }

    private void onEnter() {
        if (game.getState() == GameState.MENU) {
            if (menu.isShowingHelp()) {
                menu.setShowingHelp(false);
            } else {
                choose(menu.getSelected());
            }
        }
    }

    // ================= F09.1 menu utama =================

    private void onMenuChar(char c) {
        if (menu.isShowingHelp()) {
            menu.setShowingHelp(false);          // How to Play: tombol apa saja kembali ke menu
            return;
        }
        if (c >= '1' && c <= '0' + MainMenu.ITEMS.size()) {
            choose(c - '1');
        } else {
            menu.setMessage("Pilihan tidak valid. Tekan angka 1 sampai " + MainMenu.ITEMS.size() + ".");   // F09.1.2 poin 6
        }
    }

    private void choose(int index) {
        menu.setMessage("");
        switch (index) {
            case 0 -> startGame(1);                  // Start Game: satu pemain
            case 1 -> startGame(2);                  // Multiplayer: dua pemain (B04)
            case 2 -> menu.setShowingHelp(true);
            default -> running.set(false);           // Exit
        }
    }

    /** Start Game dan Multiplayer: map yang tidak valid menampilkan pesan dan game tidak dimulai (F00.3 poin 7). */
    private void startGame(int numberOfPlayers) {
        try {
            game.start(numberOfPlayers);
        } catch (IOException | InvalidMapException e) {
            menu.setMessage("Map tidak valid: " + e.getMessage());
            game.backToMenu();
        }
    }

    /** Restart memakai jumlah pemain yang sama dengan permainan sebelumnya (F00.4). */
    private void restartGame() {
        try {
            game.restart();
        } catch (IOException | InvalidMapException e) {
            menu.setMessage("Map tidak valid: " + e.getMessage());
            game.backToMenu();
        }
    }

    // ================= B04: tombol tiap pemain =================

    /** Tombol karakter: tiap pemain punya pemetaan sendiri, yang pertama menangani tombol itulah yang jalan. */
    private void handleKey(char c) {
        List<KeyBindings> sets = keys();
        List<Player> players = game.getPlayers();
        for (int i = 0; i < sets.size() && i < players.size(); i++) {
            if (sets.get(i).handle(c, players.get(i))) {
                return;
            }
        }
    }

    private void handleKey(SpecialKey key) {
        List<KeyBindings> sets = keys();
        List<Player> players = game.getPlayers();
        for (int i = 0; i < sets.size() && i < players.size(); i++) {
            if (sets.get(i).handle(key, players.get(i))) {
                return;
            }
        }
    }

    /**
     * Satu pemain: WASD dan panah untuk gerak, B/N/E/R/Q untuk bomb.
     * Dua pemain: Player 1 WASD + B/N/E/R/Q, Player 2 panah + L/I/O/U/J, jadi tidak ada tombol yang bentrok.
     * Dibuat ulang bila game di-restart (PlayerController baru) atau jumlah pemain berubah.
     */
    private List<KeyBindings> keys() {
        PlayerController current = game.getController();
        if (current != keysFor || keys.size() != game.getPlayerCount()) {
            BombManager bombs = game.getBombs();
            List<KeyBindings> sets = new ArrayList<>();
            if (game.getPlayerCount() == 1) {
                sets.add(KeyBindings.defaults(current, game.getBus()).bindBombKeys(bombs));
            } else {
                sets.add(KeyBindings.wasd(current, game.getBus()).bindBombKeys(bombs));
                sets.add(KeyBindings.arrows(current, game.getBus())
                        .bind('l', new PlaceBombCommand(bombs))
                        .bind('i', new SelectBombTypeCommand(bombs, BombType.NORMAL))
                        .bind('o', new SelectBombTypeCommand(bombs, BombType.PUMPED))
                        .bind('u', new SelectBombTypeCommand(bombs, BombType.REMOTE))
                        .bind('j', new DetonateRemoteCommand(bombs)));
            }
            keys = sets;
            keysFor = current;
        }
        return keys;
    }
}
