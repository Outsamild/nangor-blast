package com.nangorblast.controller;

import java.util.concurrent.atomic.AtomicBoolean;

import com.nangorblast.model.game.Game;
import com.nangorblast.view.GameView;
import com.nangorblast.view.MainMenu;

/**
 * Thread game loop: tiap tick memperbarui Game (saat PLAYING) lalu menggambar ulang.
 * Delta dihitung dari jam sistem, jadi kecepatan permainan tidak bergantung seberapa cepat komputer.
 */
public class GameLoop implements Runnable {

    private static final long TICK_MS = 50;
    private static final double MAX_DELTA = 0.25;

    private final Game game;
    private final GameView view;
    private final MainMenu menu;
    private final AtomicBoolean running;

    public GameLoop(Game game, GameView view, MainMenu menu, AtomicBoolean running) {
        this.game = game;
        this.view = view;
        this.menu = menu;
        this.running = running;
    }

    @Override
    public void run() {
        long last = System.nanoTime();
        while (running.get()) {
            long now = System.nanoTime();
            double delta = Math.min(MAX_DELTA, (now - last) / 1_000_000_000.0);
            last = now;
            game.update(delta);
            view.render(game, menu);
            try {
                Thread.sleep(TICK_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
