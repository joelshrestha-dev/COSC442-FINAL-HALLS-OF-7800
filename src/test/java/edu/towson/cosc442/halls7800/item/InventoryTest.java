package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void fullPackAcceptsMatchingStackAndRejectsDifferentKind() {
        Inventory pack = new Inventory(1);
        Potion existing = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(pack.add(existing));

        assertTrue(pack.add(new Potion(Potion.Kind.HEALING, 2)));
        assertFalse(pack.add(new Potion(Potion.Kind.HASTE, 1)));

        assertEquals(1, pack.size());
        assertSame(existing, pack.get(0));
        assertEquals(3, existing.quantity());
    }

    @Test
    void lastRemovalFreesTheSlot() {
        Inventory pack = new Inventory(1);
        Potion stack = new Potion(Potion.Kind.HEALING, 2);
        pack.add(stack);

        assertEquals(1, pack.removeOne(stack).quantity());
        assertEquals(1, pack.size());
        assertEquals(1, stack.quantity());

        assertEquals(1, pack.removeOne(stack).quantity());
        assertEquals(0, pack.size());
        assertTrue(pack.add(new Potion(Potion.Kind.HASTE, 1)));
    }

    @Test
    void pickupOrderPreservesQuantityByPotionKind() {
        Inventory forward = new Inventory(2);
        assertTrue(forward.add(new Potion(Potion.Kind.HEALING, 1)));
        assertTrue(forward.add(new Potion(Potion.Kind.HASTE, 2)));
        assertTrue(forward.add(new Potion(Potion.Kind.HEALING, 3)));

        Inventory reverse = new Inventory(2);
        assertTrue(reverse.add(new Potion(Potion.Kind.HASTE, 2)));
        assertTrue(reverse.add(new Potion(Potion.Kind.HEALING, 3)));
        assertTrue(reverse.add(new Potion(Potion.Kind.HEALING, 1)));

        assertEquals(Map.of(Potion.Kind.HEALING, 4, Potion.Kind.HASTE, 2), quantities(forward));
        assertEquals(quantities(forward), quantities(reverse));
    }

    private static Map<Potion.Kind, Integer> quantities(Inventory pack) {
        return pack.ofType(Potion.class).stream()
                .collect(Collectors.groupingBy(Potion::kind, Collectors.summingInt(Potion::quantity)));
    }
}
