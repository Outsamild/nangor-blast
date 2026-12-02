package com.nangorblast.controller;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.controller.command.SpecialKey;
import com.nangorblast.model.game.Game;
import com.nangorblast.view.MainMenu;

/**
 * Thread input CLI: membaca keyboard dari Lanterna lalu meneruskannya ke {@link GameInput}.
 * Logika menu, pause, dan kontrol player ada di GameInput supaya bisa dipakai juga oleh GUI.
 * Tidak pernah menggambar.
 */
public class InputHandler implements Runnable {

    private final Screen screen;
    private final GameInput input;
    private final AtomicBoolean running;

    public InputHandler(Screen screen, Game game, MainMenu menu, AtomicBoolean running) {
        this.screen = screen;
        this.input = new GameInput(game, menu, running);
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

    /** Menerjemahkan tombol Lanterna ke aksi GameInput. */
    private void dispatch(KeyStroke key) {
        switch (key.getKeyType()) {
            case Character -> input.onChar(Character.toLowerCase(key.getCharacter()));
            case Enter -> input.onEnter();
            case Escape -> input.onEscape();
            case ArrowUp -> input.onSpecial(SpecialKey.ARROW_UP);
            case ArrowDown -> input.onSpecial(SpecialKey.ARROW_DOWN);
            case ArrowLeft -> input.onSpecial(SpecialKey.ARROW_LEFT);
            case ArrowRight -> input.onSpecial(SpecialKey.ARROW_RIGHT);
            default -> { }
        }
    }
}