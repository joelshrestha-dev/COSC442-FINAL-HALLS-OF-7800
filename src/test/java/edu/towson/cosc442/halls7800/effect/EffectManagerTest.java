package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EffectManagerTest {

    @Test
    void repeatedPoisonIntensifies() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.POISONED, 2, 1);

        assertEquals(2, effects.magnitude(EffectType.POISONED));
        assertEquals(4, effects.remaining(EffectType.POISONED));
    }

    @ParameterizedTest
    @CsvSource({"2, 0, 1", "3, 0, 0", "4, 1, 0"})
    void shieldAbsorbsUpToItsRemainingCapacity(int damage, int expectedDamage, int remainingShield) {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.SHIELDED, 3, 3);

        assertEquals(expectedDamage, effects.absorb(damage));
        assertEquals(remainingShield, effects.magnitude(EffectType.SHIELDED));
        assertEquals(remainingShield > 0, effects.has(EffectType.SHIELDED));
    }

    @Test
    void poisonExpiresAfterItsLastDamageTick() {
        Player player = new Player("Tester", new Position(1, 1));
        EffectManager effects = player.effects();
        int health = player.hp();
        effects.apply(EffectType.POISONED, 2, 1);

        effects.tick(player, Terrain.FLOOR);
        assertEquals(health - 1, player.hp());
        assertEquals(1, effects.remaining(EffectType.POISONED));

        effects.tick(player, Terrain.FLOOR);
        assertEquals(health - 2, player.hp());
        assertFalse(effects.has(EffectType.POISONED));

        effects.tick(player, Terrain.FLOOR);
        assertEquals(health - 2, player.hp());
    }
}
