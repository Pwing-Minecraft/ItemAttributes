package net.pwing.itemattributes.item.lore;

import me.redned.config.ConfigOption;
import net.kyori.adventure.text.Component;
import net.pwing.itemattributes.item.AttributableItem;
import net.pwing.itemattributes.item.renderer.ItemRenderer;
import net.pwing.itemattributes.item.renderer.replacer.ComponentReplacer;
import net.pwing.itemattributes.item.slot.SlotHolder;
import net.pwing.itemattributes.message.Messages;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SlotsLoreCreator extends LoreCreator {

    @ConfigOption(name = "header", description = "The header to display before the slots.")
    private String header;

    @ConfigOption(name = "display", description = "The display for rendering slots.", required = true)
    private String display;

    @ConfigOption(name = "empty-display", description = "The display for rendering empty slots. Defaults to the display.")
    private String emptyDisplay;

    @ConfigOption(name = "footer", description = "The header to display after the slots.")
    private String footer;

    @ConfigOption(name = "displayed-slot-types", description = "The slot types to display.")
    private List<String> displayedSlotTypes;

    @Override
    public List<Component> createLines(AttributableItem item, @Nullable Player viewer) {
        List<SlotHolder> slots = item.getSlots().stream().filter(slot ->
                this.displayedSlotTypes == null || this.displayedSlotTypes.contains(slot.getType().name().toLowerCase(Locale.ROOT))
        ).toList();

        if (slots.isEmpty()) {
            return List.of();
        }

        List<Component> lines = new ArrayList<>();
        if (this.header != null) {
            lines.add(item.renderFromTemplate(this.header));
        }

        for (SlotHolder slot : slots) {
            String display = slot.isEmpty() && this.emptyDisplay != null ? this.emptyDisplay : this.display;
            Component renderedTemplate = item.renderFromTemplate(display);
            Component slotInfo;
            if (slot.isEmpty()) {
                slotInfo = viewer == null ? Messages.SLOT_EMPTY.toComponent() : Messages.SLOT_EMPTY.toComponent(viewer);
            } else {
                slotInfo = slot.getSlotInfo(item);
            }

            Component line = renderedTemplate.replaceText(builder -> builder.matchLiteral("%slot_info%").replacement(slotInfo));
            for (ItemRenderer renderer : ItemRenderer.RENDERERS) {
                line = renderer.renderSlot(line, slot, item, new ComponentReplacer(line));
            }

            lines.add(line);
        }

        if (this.footer != null) {
            lines.add(item.renderFromTemplate(this.footer));
        }

        return lines;
    }
}
