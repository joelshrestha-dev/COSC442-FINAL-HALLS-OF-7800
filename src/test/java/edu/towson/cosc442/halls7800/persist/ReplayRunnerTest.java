package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.ThrowCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayRunnerTest {

    @Test
    void continueReplaysPotionThrowFromSavedRun(@TempDir Path directory) {
        GameSession original = GameFactory.newGame(1L, "Tester", Difficulty.UNDERGRADUATE);
        // Seed 1 reaches a visible monster on depth 1 using only normal game inputs.
        String approach = "M:NORTH_EAST M:NORTH_EAST M:NORTH_EAST M:EAST M:NORTH_EAST M:NORTH_EAST "
                + "M:NORTH_EAST M:NORTH_EAST M:EAST M:EAST M:EAST M:EAST M:EAST S:D "
                + "M:SOUTH_EAST M:SOUTH M:SOUTH M:SOUTH";
        for (String action : approach.split(" ")) {
            CommandCodec.apply(original, action);
        }
        var pack = original.player().inventory();
        Potion potion = pack.ofType(Potion.class).get(0);
        int slot = pack.indexOf(potion);
        assertTrue(original.submit(new ThrowCommand(slot)).performed());
        assertTrue(original.messages().all().stream().anyMatch(entry -> entry.text().contains("shatters on")));
        assertTrue(pack.ofType(Potion.class).isEmpty());

        SaveStore store = new SaveStore(directory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = store.loadRun().orElseThrow();
        assertEquals("T:" + slot, saved.actions().get(saved.actions().size() - 1));
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.floor().depth(), restored.floor().depth());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.render(), restored.render());
        assertEquals(original.messages().all(), restored.messages().all());
        assertTrue(restored.player().inventory().ofType(Potion.class).isEmpty());
    }

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.floor().depth(), restored.floor().depth());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().satiety(), restored.player().satiety());
        assertEquals(original.player().inventory().items().stream().mapToInt(Item::quantity).boxed().toList(),
                restored.player().inventory().items().stream().mapToInt(Item::quantity).boxed().toList());
        assertEquals(original.player().effects().active().stream().map(Object::toString).toList(),
                restored.player().effects().active().stream().map(Object::toString).toList());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void recordedInputsPreserveTurnsLostToSnare() {
        GameSession original = gameWithSnare();
        original.submit(new MoveCommand(Direction.EAST));
        assertTrue(original.player().effects().has(EffectType.STUNNED));
        original.submit(new MoveCommand(Direction.EAST));
        assertEquals(new Position(2, 1), original.player().position());
        assertFalse(original.player().effects().has(EffectType.STUNNED));
        original.submit(new MoveCommand(Direction.EAST));
        assertEquals(new Position(3, 1), original.player().position());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = gameWithSnare();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().satiety(), restored.player().satiety());
        assertFalse(restored.player().effects().has(EffectType.STUNNED));
    }

    private static GameSession gameWithSnare() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "######", "#@...#", "######"), "Ada");
        game.contents().addTrap(new Position(2, 1), new Trap(Trap.Type.SNARE, true));
        return game;
    }
}
