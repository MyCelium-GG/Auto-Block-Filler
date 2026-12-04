package my.celium.org.autoblockrefiller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;

/** Headless tests for the refill brain over a fake container. */
class RefillBrainTest {
    static Item DIRT;
    static Item STONE;
    static Item SNOWBALL;
    static Item EGG;
    static Item SHULKER;

    @BeforeAll
    static void bootstrap() {
        // Vanilla registries headless, then bind (empty) components so plain
        // ItemStacks can be built. Assigned here because Items' class-init
        // guard needs Bootstrap first.
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        DIRT = Items.DIRT;
        STONE = Items.STONE;
        DIRT.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        STONE.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        SNOWBALL = Items.SNOWBALL;
        EGG = Items.EGG;
        SNOWBALL.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        EGG.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        SHULKER = Items.SHULKER_BOX;
        SHULKER.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    private static ItemStack stackOf(Item item, int count) {
        return new ItemStack(Holder.direct(item), count);
    }

    /** Minimal {@link Container} backed by a list. */
    static final class FakeContainer implements Container {
        private final List<ItemStack> slots;

        FakeContainer(int size) {
            slots = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                slots.add(ItemStack.EMPTY);
            }
        }

        void set(int slot, ItemStack stack) {
            slots.set(slot, stack);
        }

        @Override
        public int getContainerSize() {
            return slots.size();
        }

        @Override
        public boolean isEmpty() {
            return slots.stream().allMatch(ItemStack::isEmpty);
        }

        @Override
        public ItemStack getItem(int slot) {
            return slots.get(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = slots.get(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack taken = stack.copyWithCount(Math.min(amount, stack.getCount()));
            stack.shrink(taken.getCount());
            if (stack.isEmpty()) {
                slots.set(slot, ItemStack.EMPTY);
            }
            return taken;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = slots.get(slot);
            slots.set(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            slots.set(slot, stack);
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < slots.size(); i++) {
                slots.set(i, ItemStack.EMPTY);
            }
        }
    }

    private static FakeContainer playerLike() {
        return new FakeContainer(41);
    }

    @Test
    void refillsEmptySlotFromMainInventory() {
        FakeContainer inv = playerLike();
        inv.set(15, stackOf(DIRT, 32));

        assertTrue(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false));
        assertEquals(32, inv.getItem(3).getCount());
        assertTrue(inv.getItem(3).is(DIRT));
        assertTrue(inv.getItem(15).isEmpty());
    }

    @Test
    void respectsNonEmptySlot() {
        FakeContainer inv = playerLike();
        inv.set(3, stackOf(STONE, 5));
        inv.set(15, stackOf(DIRT, 32));

        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false));
        assertTrue(inv.getItem(3).is(STONE));
        assertEquals(32, inv.getItem(15).getCount());
    }

    @Test
    void mismatchedItemsNeverRefill() {
        FakeContainer inv = playerLike();
        inv.set(15, stackOf(STONE, 32));

        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false));
        assertTrue(inv.getItem(3).isEmpty());
    }

    @Test
    void nothingToTakeRefillsNothing() {
        FakeContainer inv = playerLike();

        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, true));
    }

    @Test
    void hotbarSourcesNeedOptIn() {
        FakeContainer main = playerLike();
        main.set(5, stackOf(DIRT, 10));
        assertFalse(RefillBrain.refillSlot(main, 3, stackOf(DIRT, 1), true, false));
        assertTrue(RefillBrain.refillSlot(main, 3, stackOf(DIRT, 1), true, true));
    }

    @Test
    void armourAndOffhandAreNeverSources() {
        FakeContainer inv = playerLike();
        inv.set(36, stackOf(DIRT, 10));
        inv.set(40, stackOf(DIRT, 10));

        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, true));
    }

    @Test
    void offhandSlotRefillsToo() {
        FakeContainer inv = playerLike();
        inv.set(20, stackOf(DIRT, 7));

        assertTrue(RefillBrain.refillSlot(inv, Inventory.SLOT_OFFHAND, stackOf(DIRT, 1), true, false));
        assertEquals(7, inv.getItem(Inventory.SLOT_OFFHAND).getCount());
    }

    @Test
    void rejectsBadInput() {
        FakeContainer inv = playerLike();
        inv.set(15, stackOf(DIRT, 1));

        assertFalse(RefillBrain.refillSlot(inv, -1, stackOf(DIRT, 1), true, false));
        assertFalse(RefillBrain.refillSlot(inv, 99, stackOf(DIRT, 1), true, false));
        assertFalse(RefillBrain.refillSlot(inv, 3, null, true, false));
    }

    @Test
    void itemsRefillLikeBlocks() {
        FakeContainer inv = playerLike();
        inv.set(12, stackOf(EGG, 16));
        inv.set(20, stackOf(SNOWBALL, 16));

        assertTrue(RefillBrain.refillSlot(inv, 0, stackOf(SNOWBALL, 1), false, false));
        assertTrue(inv.getItem(0).is(SNOWBALL));
        assertTrue(inv.getItem(12).is(EGG));
    }

    @Test
    void countsWhatIsLeft() {
        FakeContainer inv = playerLike();
        inv.set(4, stackOf(DIRT, 3));
        inv.set(12, stackOf(DIRT, 64));
        inv.set(30, stackOf(DIRT, 64));
        inv.set(31, stackOf(STONE, 64));

        assertEquals(2, RefillBrain.countLeft(inv, 0, stackOf(DIRT, 1), true, false));
        assertEquals(3, RefillBrain.countLeft(inv, 0, stackOf(DIRT, 1), true, true));
        assertEquals(0, RefillBrain.countLeft(inv, 0, stackOf(SNOWBALL, 1), false, true));
    }

    /**
     * A shulker box holding {@code stacks} in its first slots. Single items only: the headless registries
     * give items no max stack size, so bigger stacks would not survive the box's own validation.
     */
    private static ItemStack shulkerWith(ItemStack... stacks) {
        ItemStack box = stackOf(SHULKER, 1);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(stacks)));
        return box;
    }

    private static NonNullList<ItemStack> inside(ItemStack box) {
        return RefillBrain.contents(box);
    }

    @Test
    void refillsFromShulkerWhenNoLooseStackIsLeft() {
        FakeContainer inv = playerLike();
        inv.set(20, shulkerWith(stackOf(STONE, 1), stackOf(DIRT, 1), stackOf(DIRT, 1)));
        assertTrue(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false, true));
        assertTrue(inv.getItem(3).is(DIRT));
        NonNullList<ItemStack> left = inside(inv.getItem(20));
        assertTrue(left.get(0).is(STONE));
        assertTrue(left.get(1).isEmpty());
        assertTrue(left.get(2).is(DIRT));
    }

    @Test
    void looseStacksGoBeforeShulkers() {
        FakeContainer inv = playerLike();
        inv.set(15, stackOf(DIRT, 10));
        inv.set(20, shulkerWith(stackOf(DIRT, 1)));
        assertTrue(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false, true));
        assertEquals(10, inv.getItem(3).getCount());
        assertTrue(inside(inv.getItem(20)).get(0).is(DIRT));
    }

    @Test
    void shulkersOnlyWhenTurnedOn() {
        FakeContainer inv = playerLike();
        inv.set(20, shulkerWith(stackOf(DIRT, 1)));
        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false, false));
        assertFalse(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false));
        assertTrue(inside(inv.getItem(20)).get(0).is(DIRT));
    }

    @Test
    void shulkerInTheHotbarCountsToo() {
        FakeContainer inv = playerLike();
        inv.set(7, shulkerWith(stackOf(DIRT, 1)));
        assertTrue(RefillBrain.refillSlot(inv, 3, stackOf(DIRT, 1), true, false, true));
        assertTrue(inv.getItem(3).is(DIRT));
        assertTrue(inside(inv.getItem(7)).get(0).isEmpty());
    }

    @Test
    void itemsInShulkersStillMatchExactly() {
        FakeContainer inv = playerLike();
        inv.set(20, shulkerWith(stackOf(EGG, 1)));
        assertFalse(RefillBrain.refillSlot(inv, 0, stackOf(SNOWBALL, 1), false, false, true));
        assertTrue(RefillBrain.refillSlot(inv, 0, stackOf(EGG, 1), false, false, true));
    }

    @Test
    void countsStacksWaitingInShulkers() {
        FakeContainer inv = playerLike();
        inv.set(15, stackOf(DIRT, 10));
        inv.set(20, shulkerWith(stackOf(DIRT, 1), stackOf(DIRT, 1)));
        inv.set(21, shulkerWith(stackOf(DIRT, 1)));
        assertEquals(4, RefillBrain.countLeft(inv, 0, stackOf(DIRT, 1), true, false, true));
        assertEquals(1, RefillBrain.countLeft(inv, 0, stackOf(DIRT, 1), true, false, false));
    }

    @Test
    void plainItemsAreNotShulkers() {
        assertEquals(null, RefillBrain.contents(stackOf(DIRT, 1)));
        assertEquals(null, RefillBrain.contents(ItemStack.EMPTY));
    }
}
