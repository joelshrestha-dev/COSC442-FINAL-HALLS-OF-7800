package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.engine.GameRules;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Pathfinder;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DungeonGeneratorTest {

    @Test
    void sameSeedProducesSameFloor() {
        Floor first = new DungeonGenerator().generate(3, 12345L, true);
        Floor second = new DungeonGenerator().generate(3, 12345L, true);

        assertEquals(AsciiRenderer.render(first, null, false), AsciiRenderer.render(second, null, false));
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "4, 3", "61, 2", "12345, 6", "277058516, 9"})
    void generatedFloorHasReachableDownstairs(long seed, int depth) {
        Floor floor = new DungeonGenerator().generate(depth, seed, true);

        assertEquals(Terrain.STAIRS_UP, floor.terrainAt(floor.entrance()));
        assertNotNull(floor.exit());
        assertEquals(Terrain.STAIRS_DOWN, floor.terrainAt(floor.exit()));
        assertTrue(Pathfinder.reachableFrom(floor, floor.entrance(), true).contains(floor.exit()));
    }

    @Test
    void finalFloorHasAnEntranceAndNoDownstairs() {
        Floor floor = new ProceduralFloorSource(12345L).createFloor(GameRules.FINAL_DEPTH);

        assertEquals(Terrain.STAIRS_UP, floor.terrainAt(floor.entrance()));
        assertNull(floor.exit());
    }
}
