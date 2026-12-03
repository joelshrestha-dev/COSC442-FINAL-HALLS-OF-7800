package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }

    @Test
    void drinkingAnUnknownPotionIdentifiesIt() {
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));

        CommandResult result = game.submit(new UseItemCommand(slot));

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HASTE));
    }

    @Test
    void potionConsumesOneFromStackAndAppliesHaste() {
        Potion potion = new Potion(Potion.Kind.HASTE, 2);
        var pack = game.player().inventory();
        pack.add(potion);
        int slot = pack.indexOf(potion);

        assertTrue(game.submit(new UseItemCommand(slot)).performed());

        assertEquals(1, pack.get(slot).quantity());
        assertTrue(game.player().effects().has(EffectType.HASTED));
        assertEquals(1, game.turn());
    }

    @Test
    void readingWhileBlindPreservesScrollAndTurn() {
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        var pack = game.player().inventory();
        pack.add(scroll);
        int slot = pack.indexOf(scroll);
        game.player().applyEffect(EffectType.BLINDED, 3, 0);

        assertFalse(game.submit(new UseItemCommand(slot)).performed());

        assertSame(scroll, pack.get(slot));
        assertEquals(1, scroll.quantity());
        assertEquals(0, game.turn());
    }

    @Test
    void healingStopsAtMaximumHealth() {
        var player = game.player();
        var pack = player.inventory();
        Potion potion = pack.ofType(Potion.class).stream()
                .filter(item -> item.kind() == Potion.Kind.HEALING).findFirst().orElseThrow();
        int quantity = potion.quantity();
        player.takeDamage(1);

        assertTrue(game.submit(new UseItemCommand(pack.indexOf(potion))).performed());

        assertEquals(player.maxHp(), player.hp());
        int remaining = pack.ofType(Potion.class).stream()
                .filter(item -> item.kind() == Potion.Kind.HEALING).mapToInt(Potion::quantity).sum();
        assertEquals(quantity - 1, remaining);
    }
}
