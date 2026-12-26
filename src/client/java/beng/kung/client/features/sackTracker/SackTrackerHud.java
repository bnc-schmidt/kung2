package beng.kung.client.features.sackTracker;

import beng.kung.client.config.KungConfig;
import beng.kung.client.player.Sacks;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.Theme;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class SackTrackerHud extends KungHudElement {

    public SackTrackerHud() {
        super(KungConfig.SACK_TRACKER, KungConfig.SACK_TRACKER_POS_X, KungConfig.SACK_TRACKER_POS_Y, true);
    }

    /// @param graphics
    @Override
    public void draw(GuiGraphicsExtractor graphics) {
        if (!SackTracker.getTrackedItems().isEmpty()) {
            graphics.text(
                    Minecraft.getInstance().font,
                    Component.literal("Sack Tracker")
                            .withColor(Theme.COLOR_BLUE_KUNG)
                            .withStyle(ChatFormatting.BOLD),
                    0,
                    0,
                    Theme.COLOR_WHITE);
        }
        int entry = 1;
        for (Component component : getDisplayedText()) {
            graphics.text(
                    Minecraft.getInstance().font,
                    component,
                    4,
                    entry * Minecraft.getInstance().font.lineHeight,
                    Theme.COLOR_WHITE);
            entry++;
        }
    }

    private List<Component> getDisplayedText() {
        List<Component> itemList = new ArrayList<>();
        LinkedHashMap<String, Integer> trackedItems = SackTracker.getTrackedItems();
        trackedItems.forEach((name, goal) -> {
            Sacks.SackItem item = Sacks.getSackMap().get(name);
            MutableComponent itemName = Component.empty();
            if (item != null) {
                itemName.append(item.name());
                itemName.append(Component.literal(": "));
                int col = 0;
                String stock = String.format(Locale.ROOT, "%,d", item.amount());
                if (goal > -1) {
                    stock += "/" + String.format(Locale.ROOT, "%,d", goal);
                    if (item.amount() >= goal) {
                        col = Theme.COLOR_GREEN;
                    } else if (item.amount() > 0) {
                        col = Theme.COLOR_ORANGE;
                    } else {
                        col = Theme.COLOR_GREY;
                    }
                } else {
                    col = Theme.COLOR_WHITE;
                }
                itemName.append(Component.literal(stock).withColor(col));
            } else {
                itemName.append(Component.literal(name));
                itemName.append(Component.literal(": "));
                itemName.append(Component.literal("?").withColor(Theme.COLOR_GREY));
            }
            itemList.add(itemName);
        });
        return itemList;
    }

    /// @return
    @Override
    public boolean isVisible() {
        return isEnabled() && !SackTracker.getTrackedItems().isEmpty();
    }

    /// @return
    @Override
    public int getWidth() {
        int width = 0;
        for (Component component : getDisplayedText()) {
            if (Minecraft.getInstance().font.width(component) > width) {
                width = Minecraft.getInstance().font.width(component);
            }
        }
        return width;
    }

    /// @return
    @Override
    public int getHeight() {
        int entries = SackTracker.getTrackedItems().size();
        if (entries > 0) {
            entries++;
        }
        return Minecraft.getInstance().font.lineHeight * entries;
    }
}
