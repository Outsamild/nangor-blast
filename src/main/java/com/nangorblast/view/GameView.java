package com.nangorblast.view;

import com.nangorblast.model.game.Game;

/** Tampilan permainan. CLI sekarang (CliView), GUI (B01) nanti, tanpa mengubah logika game. */
public interface GameView {

    /** Gambar kondisi terbaru; dipanggil game loop setiap tick. */
    void render(Game game, MainMenu menu);
}
