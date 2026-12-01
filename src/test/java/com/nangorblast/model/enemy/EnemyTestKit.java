package com.nangorblast.model.enemy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.nangorblast.model.common.Position;
import com.nangorblast.model.map.GameMap;
import com.nangorblast.model.map.InvalidMapException;
import com.nangorblast.model.map.MapLoader;

/** Alat bantu test enemy: map dari teks dan konteks palsu dengan posisi player yang bisa diatur. */
final class EnemyTestKit {

    private EnemyTestKit() { }

    static GameMap map(String... rows) throws IOException, InvalidMapException {
        Path tmp = Files.createTempFile("enemy-test", ".txt");
        Files.write(tmp, List.of(rows));
        try {
            return MapLoader.load(tmp, new Random(1));
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /** Konteks palsu: bebas = bisa dilalui musuh; player di posisi yang diatur test. */
    static final class FakeContext implements EnemyContext {
        private final GameMap map;
        final List<Position> players = new ArrayList<>();

        FakeContext(GameMap map) {
            this.map = map;
        }

        @Override
        public GameMap getMap() {
            return map;
        }

        @Override
        public boolean isFreeFor(Enemy self, Position p) {
            return EnemyManager.isWalkableForEnemy(map, p);
        }

        @Override
        public List<Position> getPlayerPositions() {
            return players;
        }
    }

    static Position at(int x, int y) {
        return new Position(x, y);
    }
}
