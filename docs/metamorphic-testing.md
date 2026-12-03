# Task 4 — Metamorphic testing for inventory stacking

I chose metamorphic testing to check whether inventory stacking behaves
consistently when the same potions are added in different orders. This
matters because adding an item can either open a new slot or merge into
an existing stack, even when the pack is full.

In `InventoryTest.pickupOrderPreservesQuantityByPotionKind`, I add the
same potion stacks in two different orders to separate two-slot packs.
The expected relationship is that both orders produce the same total
quantity by potion kind when all the items fit. The test compares the
totals across both packs and checks the expected quantities of four
healing potions and two haste potions.

The test passed in the 68-test Maven verification run. It adds regression
protection for order-dependent stacking mistakes in the inventory. The
result applies to the two orderings tested.

To reproduce on Windows, run
`.\mvnw.cmd "-Dtest=InventoryTest#pickupOrderPreservesQuantityByPotionKind" test`.
The test also runs as part of the regular Maven verification in CI.