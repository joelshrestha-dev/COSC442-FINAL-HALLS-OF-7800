package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import org.junit.jupiter.api.Test;

class HighScoreTableTest {

    private static HighScoreTable.Entry entry(String name, int score) {
        return new HighScoreTable.Entry(score, name, 3, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 500, 1L, "2026-11-09");
    }

    @Test
    void entriesAreKeptHighestFirst() {
        HighScoreTable table = new HighScoreTable();
        table.add(entry("Low", 100));
        int rank = table.add(entry("High", 900));

        assertEquals(1, rank);
        assertEquals("High", table.entries().get(0).name());
    }

    @Test
    void fullTableRejectsTieAtCutoffAndAdmitsHigherScore() {
        HighScoreTable table = new HighScoreTable();
        for (int i = 0; i < HighScoreTable.CAPACITY; i++) {
            table.add(entry("Player " + i, 100 + i * 10));
        }

        assertFalse(table.qualifies(100));
        assertTrue(table.qualifies(101));
        assertEquals(HighScoreTable.CAPACITY, table.add(entry("New cutoff", 101)));
        assertEquals(HighScoreTable.CAPACITY, table.entries().size());
        assertEquals("New cutoff", table.entries().get(HighScoreTable.CAPACITY - 1).name());
    }

    @Test
    void textRoundTripPreservesSortedEntries() {
        HighScoreTable table = new HighScoreTable();
        table.add(entry("Ada Lovelace", 100));
        table.add(entry("Grace Hopper", 900));

        assertEquals(table.entries(), HighScoreTable.parse(table.toText()).entries());
    }
}
