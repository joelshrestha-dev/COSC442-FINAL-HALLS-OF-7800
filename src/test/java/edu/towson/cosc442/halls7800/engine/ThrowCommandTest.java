package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ThrowCommandTest {
    private static final Position TARGET = new Position(3, 1);

    @ParameterizedTest
    @CsvSource({
        "POISON, POISONED, 6, 2",
        "CONFUSION, CONFUSED, 8, 0",
        "BLINDNESS, BLINDED, 10, 0",
        "LIQUID_FIRE, BURNING, 4, 2"
    })
    void harmfulPotionAffectsOnlyNearestTarget(Potion.Kind kind, EffectType effect, int duration, int strength) {
        GameSession game = game("#@........#");
        Monster farther = monster(game, new Position(5, 1), MonsterType.OFF_BY_ONE_GOBLIN);
        Monster target = monster(game, TARGET, MonsterType.OFF_BY_ONE_GOBLIN);
        Potion potion = new Potion(kind, 2);
        int slot = add(game, potion);
        assertFalse(game.identification().isKnown(kind));

        // Inspect the impact before a monster turn can tick its status effects.
        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(game.player().actionCost(), result.timeCost());
        assertEquals(1, potion.quantity());
        assertEquals(duration, target.effects().remaining(effect));
        assertEquals(strength, target.effects().magnitude(effect));
        assertEquals(target.maxHp(), target.hp());
        assertFalse(farther.effects().has(effect));
        assertFalse(game.player().effects().has(effect));
        assertTrue(game.identification().isKnown(kind));
        assertTrue(game.itemsAt(TARGET).isEmpty());
        assertAlerted(game, target);
    }

    @ParameterizedTest
    @EnumSource(value = Potion.Kind.class, names = {
        "HEALING", "VITALITY", "HASTE", "SHIELDING", "CLEANSING", "REGENERATION"
    })
    void beneficialPotionIsWastedWithoutIdentification(Potion.Kind kind) {
        GameSession game = game("#@........#");
        Monster target = monster(game, TARGET, MonsterType.OFF_BY_ONE_GOBLIN);
        target.takeDamage(1);
        int health = target.hp();
        int slot = add(game, new Potion(kind, 2));
        int quantity = game.player().inventory().get(slot).quantity();
        boolean knownBefore = game.identification().isKnown(kind);

        assertTrue(new ThrowCommand(slot).execute(game).performed());

        assertEquals("The potion was wasted.", game.messages().lastText());
        assertEquals(quantity - 1, game.player().inventory().get(slot).quantity());
        assertEquals(health, target.hp());
        assertTrue(target.effects().isEmpty());
        assertEquals(knownBefore, game.identification().isKnown(kind));
        assertTrue(game.itemsAt(TARGET).isEmpty());
        assertAlerted(game, target);
    }

    @ParameterizedTest
    @CsvSource({
        "POISON, POISONED, FIREWALL_ELEMENTAL, false",
        "LIQUID_FIRE, BURNING, FIREWALL_ELEMENTAL, false",
        "LIQUID_FIRE, BURNING, OFF_BY_ONE_GOBLIN, true"
    })
    void resistedPotionStillAlertsTarget(Potion.Kind kind, EffectType effect, MonsterType type, boolean wet) {
        GameSession game = game("#@........#");
        Monster target = monster(game, TARGET, type);
        if (wet) {
            target.applyEffect(EffectType.WET, 5, 0);
        }
        int slot = add(game, new Potion(kind, 1));

        assertTrue(new ThrowCommand(slot).execute(game).performed());

        assertFalse(target.effects().has(effect));
        assertFalse(game.identification().isKnown(kind));
        assertEquals("The potion has no effect.", game.messages().lastText());
        assertAlerted(game, target);
    }

    @Test
    void equallyDistantTargetsKeepTheFirstMonster() {
        GameSession game = game("#..@......#");
        Monster first = monster(game, new Position(1, 1), MonsterType.OFF_BY_ONE_GOBLIN);
        Monster second = monster(game, new Position(5, 1), MonsterType.OFF_BY_ONE_GOBLIN);
        int slot = add(game, new Potion(Potion.Kind.CONFUSION, 1));

        assertTrue(new ThrowCommand(slot).execute(game).performed());

        assertTrue(first.effects().has(EffectType.CONFUSED));
        assertFalse(second.effects().has(EffectType.CONFUSED));
    }

    @Test
    void replayTokenPreservesNonzeroInventorySlot() {
        ThrowCommand command = new ThrowCommand(4);

        assertEquals("T:4", command.encode());
        assertEquals(4, command.slot());
    }

    @Test
    void poisonStacksAndIdentifiesWhenTargetIsAlreadyPoisoned() {
        GameSession game = game("#@........#");
        Monster target = monster(game, TARGET, MonsterType.OFF_BY_ONE_GOBLIN);
        target.applyEffect(EffectType.POISONED, 4, 1);

        assertTrue(new ThrowCommand(add(game, new Potion(Potion.Kind.POISON, 1))).execute(game).performed());

        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(3, target.effects().magnitude(EffectType.POISONED));
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
    }

    @Test
    void liquidFireIgnitesGrassEvenWhenTargetResistsBurning() {
        GameSession game = game("#@........#");
        Monster target = monster(game, TARGET, MonsterType.FIREWALL_ELEMENTAL);
        game.floor().setTerrain(TARGET, Terrain.TALL_GRASS);
        game.refreshVisibility();

        assertTrue(new ThrowCommand(add(game, new Potion(Potion.Kind.LIQUID_FIRE, 1))).execute(game).performed());

        assertTrue(game.contents().fireAt(TARGET) > 0);
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void chasmStopsLiquidFireWhichShattersAndIgnitesItsLandingTile() {
        GameSession game = game("#@:.......#");
        Monster target = monster(game, TARGET, MonsterType.OFF_BY_ONE_GOBLIN);
        Position landing = game.player().position();
        game.floor().setTerrain(landing, Terrain.TALL_GRASS);
        Potion potion = new Potion(Potion.Kind.LIQUID_FIRE, 2);

        assertTrue(new ThrowCommand(add(game, potion)).execute(game).performed());

        assertTrue(game.contents().fireAt(landing) > 0);
        assertTrue(game.messages().lastText().contains("falls short"));
        assertTrue(game.itemsAt(landing).isEmpty());
        assertEquals(1, potion.quantity());
        assertTrue(target.isAsleep());
        assertTrue(target.effects().isEmpty());
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void rejectedThrowsDoNotSpendATurnOrConsumePotion() {
        GameSession game = game("#@.#......#");
        monster(game, new Position(4, 1), MonsterType.OFF_BY_ONE_GOBLIN);
        Potion potion = new Potion(Potion.Kind.POISON, 2);
        int slot = add(game, potion);

        assertFalse(game.submit(new ThrowCommand(slot)).performed());
        assertFalse(game.submit(new ThrowCommand(-1)).performed());
        assertFalse(game.submit(new ThrowCommand(0)).performed());

        assertEquals(0, game.turn());
        assertEquals(2, potion.quantity());
    }

    @ParameterizedTest
    @CsvSource({"7, true", "8, false"})
    void potionAndDartShareRangeBoundary(int distance, boolean inRange) {
        GameSession game = game("#@........#");
        monster(game, new Position(1 + distance, 1), MonsterType.OFF_BY_ONE_GOBLIN);
        for (Item item : new Item[] {
                new Potion(Potion.Kind.CONFUSION, 2), new ThrownWeapon(ThrownWeapon.Kind.DART, 2)}) {
            int slot = add(game, item);
            assertEquals(inRange, new ThrowCommand(slot).execute(game).performed());
            assertEquals(inRange ? 1 : 2, item.quantity());
        }
    }

    @ParameterizedTest
    @CsvSource({"false", "true"})
    void dartRemainsRecoverableAfterHitOrBlockedFlight(boolean blocked) {
        GameSession game = game(blocked ? "#@:.......#" : "#@........#");
        Monster target = monster(game, TARGET, MonsterType.OFF_BY_ONE_GOBLIN);
        ThrownWeapon dart = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        Position landing = blocked ? game.player().position() : TARGET;

        assertTrue(game.submit(new ThrowCommand(add(game, dart))).performed());

        assertEquals(1, game.turn());
        assertEquals(1, dart.quantity());
        assertTrue(game.itemsAt(landing).stream().anyMatch(ThrownWeapon.class::isInstance));
        if (blocked) {
            assertTrue(game.messages().all().stream().anyMatch(entry -> entry.text().contains("falls short")));
            assertEquals(target.maxHp(), target.hp());
        } else {
            assertTrue(target.hp() < target.maxHp());
        }
    }

    private static GameSession game(String row) {
        String wall = "#".repeat(row.length());
        return new GameSession(1L, new FixedFloorSource().add("Room", wall, row, wall), "Tester");
    }

    private static Monster monster(GameSession game, Position position, MonsterType type) {
        Monster monster = new Monster(type, position, true);
        game.addMonster(monster);
        return monster;
    }

    private static int add(GameSession game, Item item) {
        var pack = game.player().inventory();
        assertTrue(pack.add(item));
        return pack.indexOf(item);
    }

    private static void assertAlerted(GameSession game, Monster target) {
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
    }
}
