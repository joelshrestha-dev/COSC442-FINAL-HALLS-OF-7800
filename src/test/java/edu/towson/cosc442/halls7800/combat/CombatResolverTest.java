package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterTrait;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void missLeavesHealthUnchanged() {
        int health = goblin.hp();

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), new ScriptedRng(99));

        assertFalse(result.hit());
        assertEquals(0, result.damage());
        assertEquals(health, goblin.hp());
    }

    @Test
    void criticalHitAmplifiesDamageAndBypassesArmor() {
        var attack = AttackProfile.basic(10, 3, 3, 100, "hit");

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(0, 0, 0));

        assertTrue(result.critical());
        assertEquals(5, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 5, goblin.hp());
    }

    @Test
    void immuneDefenderTakesNoDamageOrEffect() {
        MonsterType fireImmuneType = Arrays.stream(MonsterType.values())
                .filter(type -> type.has(MonsterTrait.FIRE_IMMUNE)).findFirst().orElseThrow();
        Monster immune = new Monster(fireImmuneType, new Position(2, 1), false);
        var attack = new AttackProfile(10, 3, 3, DamageType.FIRE, 0, EffectType.BURNING, 100, 3, 1, "burn");
        int health = immune.hp();

        AttackResult result = CombatResolver.resolve(player, immune, attack, new ScriptedRng(0, 99, 0));

        assertTrue(result.immune());
        assertEquals(0, result.damage());
        assertEquals(health, immune.hp());
        assertFalse(immune.effects().has(EffectType.BURNING));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void poisonRequiresDamageThroughShield(int shield) {
        goblin.applyEffect(EffectType.SHIELDED, 3, shield);
        var attack = new AttackProfile(10, 3, 3, DamageType.ARCANE, 0, EffectType.POISONED, 100, 3, 1, "bite");

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(0, 99, 0, 0));

        assertEquals(Math.max(0, 3 - shield), result.damage());
        assertEquals(Math.min(3, shield), result.absorbed());
        assertEquals(shield < 3, goblin.effects().has(EffectType.POISONED));
        assertEquals(shield < 3 ? EffectType.POISONED : null, result.inflicted());
    }
}
