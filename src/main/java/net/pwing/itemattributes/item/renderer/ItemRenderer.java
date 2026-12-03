package net.pwing.itemattributes.item.renderer;

import net.kyori.adventure.text.Component;
import net.pwing.itemattributes.item.AttributableItem;
import net.pwing.itemattributes.item.renderer.replacer.Replacer;
import net.pwing.itemattributes.item.slot.SlotHolder;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public interface ItemRenderer {
    List<ItemRenderer> RENDERERS = new CopyOnWriteArrayList<>(List.of(
            new DurabilityRenderer(),
            new TierRenderer(),
            new UserDataRenderer()
    ));

    /**
     * Registers a renderer, so other plugins can provide their own %placeholders% in item
     * names and lore.
     *
     * @param renderer the renderer
     */
    static void register(ItemRenderer renderer) {
        RENDERERS.add(renderer);
    }

    /**
     * Unregisters a renderer, i.e. when the plugin that registered it disables.
     *
     * @param renderer the renderer
     */
    static void unregister(ItemRenderer renderer) {
        RENDERERS.remove(renderer);
    }

    String render(String text, AttributableItem item, Replacer<String> replacer);

    Component render(Component component, AttributableItem item, Replacer<Component> replacer);

    /**
     * Renders placeholders that depend on one slot, in the slot lines of a {@code slots} lore
     * section (i.e. next to {@code %slot_info%}).
     *
     * @param component the slot line
     * @param slot the slot the line is for
     * @param item the item
     * @param replacer replaces placeholders in the line
     * @return the rendered line
     */
    default Component renderSlot(Component component, SlotHolder slot, AttributableItem item, Replacer<Component> replacer) {
        return component;
    }
}
