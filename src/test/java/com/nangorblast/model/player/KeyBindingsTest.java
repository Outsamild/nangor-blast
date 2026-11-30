package com.nangorblast.model.player;

import static com.nangorblast.model.player.PlayerTestKit.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.nangorblast.controller.command.KeyBindings;
import com.nangorblast.controller.command.SpecialKey;

class KeyBindingsTest {

    private static final String[] OPEN = {"#P...........#", "#............#"};

    @Test
    void arrowKeysMoveInAllFourDirections() {
        PlayerTestKit k = new PlayerTestKit(OPEN);
        k.press(SpecialKey.ARROW_RIGHT);
        k.tick(0.25);
        k.press(SpecialKey.ARROW_DOWN);
        k.tick(0.25);
        assertEquals(at(2, 2), k.pos());
        k.press(SpecialKey.ARROW_LEFT);
        k.tick(0.25);
        k.press(SpecialKey.ARROW_UP);
        k.tick(0.25);
        assertEquals(at(1, 1), k.pos());
    }

    @Test
    void wasdStillWorksAndUppercaseCountsToo() {
        PlayerTestKit k = new PlayerTestKit(OPEN);
        k.walk('D');
        k.walk('s');
        assertEquals(at(2, 2), k.pos());
    }

    @Test
    void mixingWasdAndArrowsRespectsTheSameSpeedLimit() {
        PlayerTestKit k = new PlayerTestKit(OPEN);
        k.press('d');
        k.press(SpecialKey.ARROW_RIGHT); // ditekan sebelum jeda gerak habis → diabaikan
        assertEquals(at(2, 1), k.pos());
    }

    @Test
    void separateBindingsForTwoPlayersDoNotOverlap() {
        PlayerTestKit k = new PlayerTestKit(OPEN);
        KeyBindings p1 = KeyBindings.wasd(k.controller, k.bus);
        KeyBindings p2 = KeyBindings.arrows(k.controller, k.bus);
        assertTrue(p1.forKey('w').isPresent());
        assertFalse(p1.forKey(SpecialKey.ARROW_UP).isPresent());
        assertTrue(p2.forKey(SpecialKey.ARROW_UP).isPresent());
        assertFalse(p2.forKey('w').isPresent());
    }

    @Test
    void unmappedKeyIsIgnored() {
        PlayerTestKit k = new PlayerTestKit(OPEN);
        assertFalse(k.keys.handle('z', k.player));
        assertEquals(at(1, 1), k.pos());
    }
}
