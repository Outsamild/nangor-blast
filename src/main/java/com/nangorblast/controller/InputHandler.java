package com.nangorblast.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.controller.command.SpecialKey;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.model.map.InvalidMapException;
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

    private KeyBindings keys;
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
                    keys().handle(c, game.getPlayer());
                }
            }
            case PAUSED -> {
                switch (c) {
                    case 'p' -> game.resume();
                    case 'r' -> startGame();
                    case 'm' -> game.backToMenu();
                    default -> { }
                }
            }
            case WIN, LOSE -> {
                if (c == 'r') {
                    startGame();
                } else if (c == 'm') {
                    game.backToMenu();
                }
            }
        }
    }

    private void onSpecial(SpecialKey key) {
        GameState state = game.getState();
        if (state == GameState.PLAYING) {
            keys().handle(key, game.getPlayer());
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
            menu.setMessage("Pilihan tidak valid. Tekan 1, 2, atau 3.");   // F09.1.2 poin 6
        }
    }

    private void choose(int index) {
        menu.setMessage("");
        switch (index) {
            case 0 -> startGame();
            case 1 -> menu.setShowingHelp(true);
            default -> running.set(false);       // Exit
        }
    }

    /** Start Game dan Restart: map yang tidak valid menampilkan pesan dan game tidak dimulai (F00.3 poin 7). */
    private void startGame() {
        try {
            game.start();
        } catch (IOException | InvalidMapException e) {
            menu.setMessage("Map tidak valid: " + e.getMessage());
            game.backToMenu();
        }
    }

    /** KeyBindings dibuat ulang bila game di-restart (PlayerController baru). */
    private KeyBindings keys() {
        PlayerController current = game.getController();
        if (keys == null || current != keysFor) {
            keys = KeyBindings.defaults(current, game.getBus()).bindBombKeys(game.getBombs());
            keysFor = current;
        }
        return keys;
    }
}
