package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class FieldOfViewTest {

    @Test
    void wallHidesTilesBehindIt() {
        Floor floor = FloorParser.parse("test", 1,
                "#########",
                "#@..#...#",
                "#########");

        Set<Position> visible = FieldOfView.compute(floor, new Position(1, 1), 8);

        assertTrue(visible.contains(new Position(3, 1)));
        assertTrue(visible.contains(new Position(4, 1)), "the wall itself is visible");
        assertFalse(visible.contains(new Position(5, 1)));
    }

    @Test
    void visibilityIncludesRadiusBoundaryAndExcludesNextTile() {
        Floor floor = FloorParser.parse("test", 1, "#######", "#@....#", "#######");
        Position origin = new Position(1, 1);
        Position boundary = new Position(3, 1);
        Position outside = new Position(4, 1);

        Set<Position> visible = FieldOfView.compute(floor, origin, 2);

        assertTrue(visible.contains(boundary));
        assertFalse(visible.contains(outside));
        assertTrue(FieldOfView.canSee(floor, origin, boundary, 2));
        assertFalse(FieldOfView.canSee(floor, origin, outside, 2));
    }
}
