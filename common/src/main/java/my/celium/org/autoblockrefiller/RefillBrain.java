package my.celium.org.autoblockrefiller;

import java.util.UUID;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * The refill brain: no loader APIs, no events - pure inventory logic plus a
 * two-tick-deferred entry point.
 *
 * <p>Why deferred? Loader hooks fire <em>before</em> the block is placed (or
 * the snowball thrown), so the slot state isn't final yet. Two ticks later the
 * use has resolved: if the recorded slot is empty, it used up the last item and
 * a refill is due; if anything is there (placement failed, player switched
 * items), the slot is respected and nothing happens.
 *
 * <p>Blocks match by item alone, so a renamed stack of stone still refills
 * stone. Everything else (snowballs, rockets, potions) must match exactly,
 * so a splash potion of healing is never replaced by one of poison.
 *
 * <p>Loose stacks in the inventory go first; shulker boxes carried in the
 * inventory are the reserve, searched only when no loose stack is left.
 */
public final class RefillBrain {
    private RefillBrain() {
    }

    /** Deferred check; safe to call even if the player logged out meanwhile. */
    public static void refillLater(MinecraftServer server, UUID playerId, int slot, ItemStack used, boolean block) {
        if (server == null || playerId == null || used == null || used.isEmpty()) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        if (player == null || player.isRemoved()) {
            return;
        }
        Inventory inventory = player.getInventory();
        boolean empty = slot >= 0 && slot < inventory.getContainerSize() && inventory.getItem(slot).isEmpty();
        if (!empty) {
            return;
        }
        boolean hotbar = RefillMod.searchHotbar.get();
        boolean shulkers = RefillMod.shulkerBoxes.get();
        if (refillSlot(inventory, slot, used, block, hotbar, shulkers)) {
            RefillStats.refilled(used.getItem(), slot == Inventory.SLOT_OFFHAND);
            RefillFeedback.refilled(player, used, countLeft(inventory, slot, used, block, hotbar, shulkers));
        } else {
            RefillStats.ranOut();
            RefillFeedback.ranOut(player, used);
        }
    }

    /**
     * Moves a whole matching stack into {@code slot} when it is empty.
     *
     * @param inventory any container (usually the player's inventory)
     * @param slot target slot index
     * @param used what was in the slot before it ran out
     * @param block match by item alone (blocks) instead of item plus components
     * @param searchHotbar also consider hotbar slots 0-8 as sources
     * @return whether a refill happened
     */
    public static boolean refillSlot(Container inventory, int slot, ItemStack used, boolean block, boolean searchHotbar) {
        return refillSlot(inventory, slot, used, block, searchHotbar, false);
    }

    /**
     * Like {@link #refillSlot(Container, int, ItemStack, boolean, boolean)}, and when no loose stack is
     * left and {@code shulkers} is on, takes the stack out of a shulker box in the inventory.
     *
     * @param shulkers also take refills out of shulker boxes carried in slots 0-35
     * @return whether a refill happened
     */
    public static boolean refillSlot(Container inventory, int slot, ItemStack used, boolean block, boolean searchHotbar,
                                     boolean shulkers) {
        if (slot < 0 || slot >= inventory.getContainerSize() || used == null || used.isEmpty()) {
            return false;
        }
        if (!inventory.getItem(slot).isEmpty()) {
            return false;
        }
        int source = findSource(inventory, slot, used, block, searchHotbar);
        if (source < 0) {
            return shulkers && refillFromShulker(inventory, slot, used, block);
        }
        ItemStack moving = inventory.getItem(source);
        inventory.setItem(source, ItemStack.EMPTY);
        inventory.setItem(slot, moving);
        inventory.setChanged();
        return true;
    }

    /**
     * First matching source slot: main inventory first, then (optionally) the
     * hotbar. Armour, offhand and crafting slots are never sources.
     */
    static int findSource(Container inventory, int skipSlot, ItemStack used, boolean block, boolean searchHotbar) {
        int size = inventory.getContainerSize();
        for (int slot = 9; slot < Math.min(36, size); slot++) {
            if (slot != skipSlot && matches(inventory.getItem(slot), used, block)) {
                return slot;
            }
        }
        if (searchHotbar) {
            for (int slot = 0; slot < Math.min(9, size); slot++) {
                if (slot != skipSlot && matches(inventory.getItem(slot), used, block)) {
                    return slot;
                }
            }
        }
        return -1;
    }

    /**
     * Takes the first matching stack out of the first shulker box (inventory order) that holds one, and
     * puts it into {@code slot}. The box keeps everything else, in the same places.
     */
    static boolean refillFromShulker(Container inventory, int slot, ItemStack used, boolean block) {
        int size = Math.min(36, inventory.getContainerSize());
        for (int boxSlot = 0; boxSlot < size; boxSlot++) {
            if (boxSlot == slot) {
                continue;
            }
            ItemStack box = inventory.getItem(boxSlot);
            NonNullList<ItemStack> items = contents(box);
            if (items == null) {
                continue;
            }
            for (int i = 0; i < items.size(); i++) {
                if (matches(items.get(i), used, block)) {
                    ItemStack moving = items.get(i);
                    items.set(i, ItemStack.EMPTY);
                    box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
                    inventory.setItem(slot, moving);
                    inventory.setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    /** Matching stacks waiting inside shulker boxes in slots 0-35, except {@code skipSlot}. */
    static int countInShulkers(Container inventory, int skipSlot, ItemStack used, boolean block) {
        int left = 0;
        int size = Math.min(36, inventory.getContainerSize());
        for (int boxSlot = 0; boxSlot < size; boxSlot++) {
            NonNullList<ItemStack> items = boxSlot == skipSlot ? null : contents(inventory.getItem(boxSlot));
            if (items != null) {
                for (ItemStack stack : items) {
                    if (matches(stack, used, block)) {
                        left++;
                    }
                }
            }
        }
        return left;
    }

    /** The 27 slots of a single shulker box item, or {@code null} when {@code stack} is not one. */
    static NonNullList<ItemStack> contents(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock)) {
            return null;
        }
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return null;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        contents.copyInto(items);
        return items;
    }

    /** How many more refills are waiting: matching stacks left in the places refills come from. */
    static int countLeft(Container inventory, int skipSlot, ItemStack used, boolean block, boolean searchHotbar,
                         boolean shulkers) {
        return countLeft(inventory, skipSlot, used, block, searchHotbar)
                + (shulkers ? countInShulkers(inventory, skipSlot, used, block) : 0);
    }

    /** How many more refills are waiting as loose stacks. */
    static int countLeft(Container inventory, int skipSlot, ItemStack used, boolean block, boolean searchHotbar) {
        int left = 0;
        int size = inventory.getContainerSize();
        for (int slot = searchHotbar ? 0 : 9; slot < Math.min(36, size); slot++) {
            if (slot != skipSlot && matches(inventory.getItem(slot), used, block)) {
                left++;
            }
        }
        return left;
    }

    static boolean matches(ItemStack stack, ItemStack used, boolean block) {
        if (stack.isEmpty()) {
            return false;
        }
        return block ? stack.is(used.getItem()) : ItemStack.isSameItemSameComponents(stack, used);
    }
}
