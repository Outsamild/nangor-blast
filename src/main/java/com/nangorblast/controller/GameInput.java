package com.nangorblast.controller;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.controller.command.SpecialKey;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.player.PlayerController;
import com.nangorblast.view.MainMenu;

public class GameInput {
    private final Game game;
    private final MainMenu menu;
    private final AtomicBoolean running;
    private KeyBindings keys;
    private PlayerController keysFor;

    public GameInput(Game game, MainMenu menu, AtomicBoolean running) {
        this.game = game;
        this.menu = menu;
        this.running = running;
    }

    /** Escape: pause saat bermain. */
    public void onEscape() {
        if (game.getState() == GameState.PLAYING) {
            game.pause();
        }
    }

    public void onChar(char c) {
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
            case LOSE, WIN   -> {
                if (c == 'r') {
                    startGame();
                } else if (c == 'm') {
                    game.backToMenu();
                }
            }
        }
    }          // pindahkan, ubah private -> public
    public void onSpecial(SpecialKey key) {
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
    }   // pindahkan, ubah private -> public
    public void onEnter() {
        if (game.getState() == GameState.MENU) {
            if (menu.isShowingHelp()) {
                menu.setShowingHelp(false);
            } else {
                choose(menu.getSelected());
            }
        }
    }               // pindahkan, ubah private -> public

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