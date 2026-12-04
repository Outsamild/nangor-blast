package com.nangorblast.controller.command;

import com.nangorblast.model.common.GameActionException;
import com.nangorblast.model.player.Player;

/**
 * Command pattern: setiap tombol dipetakan ke satu objek aksi yang menyimpan penerimanya
 * (receiver). Input handler (Lanterna/Swing) tidak perlu tahu cara kerja aksinya.
 */
@FunctionalInterface
public interface PlayerCommand {
    void execute(Player player) throws GameActionException;
}
