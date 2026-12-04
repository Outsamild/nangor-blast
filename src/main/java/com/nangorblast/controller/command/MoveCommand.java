package com.nangorblast.controller.command;

import com.nangorblast.model.common.Direction;
import com.nangorblast.model.player.Player;
import com.nangorblast.model.player.PlayerController;

/** F01.2.3: tombol arah → player bergerak satu tile bila tidak terhalang. */
public class MoveCommand implements PlayerCommand {

    private final PlayerController controller;
    private final Direction direction;

    public MoveCommand(PlayerController controller, Direction direction) {
        this.controller = controller;
        this.direction = direction;
    }

    @Override
    public void execute(Player player) {
        controller.requestMove(player, direction);
    }

    public Direction getDirection() {
        return direction;
    }
}
