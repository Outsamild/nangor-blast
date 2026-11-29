package com.nangorblast.model.player;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.common.Position;

/**
 * Satu aturan "tile ini tidak boleh dimasuki player" (F01.2.1 poin 2).
 * PlayerController sudah memasang aturan block/batas map, enemy, dan player lain. Modul lain
 * menambah aturannya sendiri tanpa mengubah PlayerController (Open/Closed), contohnya:
 *
 * <pre>
 * controller.addMovementRule((player, target, dir) -> bombManager.hasBombAt(target)); // F02
 * </pre>
 */
@FunctionalInterface
public interface MovementRule {

    /**
     * @return true bila player tidak boleh masuk ke target. Aturan boleh melakukan aksi
     *         sampingan saat menghalangi (misalnya B02 menendang bomb di target).
     */
    boolean blocks(Player player, Position target, Direction direction);
}
