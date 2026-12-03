package net.pwing.itemattributes.item.event;

import net.pwing.itemattributes.item.AttributableItem;
import net.pwing.itemattributes.item.slot.SlotHolder;
import net.pwing.itemattributes.item.slot.SlotType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Called when a slot creator (gem, artifact, ...) is about to be combined onto an item, after
 * ItemAttributes' own checks passed. Cancelling it rejects the combination.
 *
 * <p>Called both for previews (the anvil result, checking a drag) and for the actual combination,
 * so a listener's answer should only depend on the items involved.
 */
public class SlotCombineEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final AttributableItem item;
    private final ItemStack slotCreator;
    private final Map<SlotType, List<SlotHolder>> incomingSlots;
    private final Player viewer;
    private final boolean preview;

    private boolean cancelled;

    public SlotCombineEvent(AttributableItem item, ItemStack slotCreator, Map<SlotType, List<SlotHolder>> incomingSlots, @Nullable Player viewer, boolean preview) {
        this.item = item;
        this.slotCreator = slotCreator;
        // Immutable all the way down, so listeners can't change what gets combined
        Map<SlotType, List<SlotHolder>> copy = new EnumMap<>(SlotType.class);
        incomingSlots.forEach((type, slots) -> copy.put(type, List.copyOf(slots)));
        this.incomingSlots = Map.copyOf(copy);
        this.viewer = viewer;
        this.preview = preview;
    }

    /**
     * Gets the item the slots are combined onto, before the combination.
     *
     * @return the item receiving the slots
     */
    public AttributableItem getItem() {
        return this.item;
    }

    /**
     * Gets the item providing the slots.
     *
     * @return the slot creator
     */
    public ItemStack getSlotCreator() {
        return this.slotCreator;
    }

    /**
     * Gets the slots that would be filled on the item, by type.
     *
     * @return the incoming slots, immutable
     */
    public Map<SlotType, List<SlotHolder>> getIncomingSlots() {
        return this.incomingSlots;
    }

    /**
     * Gets the player combining the items, if known.
     *
     * @return the player, or null
     */
    @Nullable
    public Player getViewer() {
        return this.viewer;
    }

    /**
     * Gets whether this is only a check (anvil preview, drag validation) and nothing is
     * combined yet.
     *
     * @return whether this is a preview
     */
    public boolean isPreview() {
        return this.preview;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
