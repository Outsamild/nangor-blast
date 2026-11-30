package com.nangorblast.model.game;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.model.map.InvalidMapException;

/** Tes F00.3: validasi map. */
class MapValidatorTest {

    /** Map kosong 14 x 10 yang valid: 1 Player, 5 Normal Enemy, 1 Boss, 1 pintu keluar. */
    private static List<String> validRows() {
        List<String> rows = new ArrayList<>();
        for (int y = 0; y < 10; y++) {
            StringBuilder sb = new StringBuilder();
            for (int x = 0; x < 14; x++) {
                sb.append(y == 0 || y == 9 || x == 0 || x == 13 ? '#' : '.');
            }
            rows.add(sb.toString());
        }
        set(rows, 1, 1, 'P');
        set(rows, 12, 1, 'X');
        set(rows, 6, 6, 'B');
        for (int x = 3; x <= 11; x += 2) {
            set(rows, x, 3, 'E');
        }
        return rows;
    }

    private static void set(List<String> rows, int x, int y, char c) {
        StringBuilder sb = new StringBuilder(rows.get(y));
        sb.setCharAt(x, c);
        rows.set(y, sb.toString());
    }

    @Test
    void redMountainMapIsValid() {
        assertDoesNotThrow(() -> MapValidator.validate(Path.of("config", "maps", "red_mountain.txt")));
    }

    @Test
    void acceptsValidMap() {
        assertDoesNotThrow(() -> MapValidator.validate(validRows()));
    }

    @Test
    void rejectsMapWithoutPlayerSpawn() {
        List<String> rows = validRows();
        set(rows, 1, 1, '.');
        assertThrows(InvalidMapException.class, () -> MapValidator.validate(rows));
    }

    @Test
    void rejectsWrongNumberOfEnemies() {
        List<String> rows = validRows();
        set(rows, 3, 3, '.');
        assertThrows(InvalidMapException.class, () -> MapValidator.validate(rows));
    }

    @Test
    void rejectsExitThatCannotBeReached() {
        List<String> rows = validRows();
        for (int y = 1; y < 9; y++) {
            set(rows, 2, y, '#');         // tembok yang memisahkan Player dari sisanya
        }
        assertThrows(InvalidMapException.class, () -> MapValidator.validate(rows));
    }
}
