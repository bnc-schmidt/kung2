package beng.kung.client.features.util.sackTracker;

import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SackTrackerHud extends KungHudElement {

    public SackTrackerHud() {
        super(KungConfig.SACK_TRACKER, KungConfig.SACK_TRACKER_POS_X, KungConfig.SACK_TRACKER_POS_Y, true);
    }

    /// @param graphics
    @Override
    public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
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
        int counter = 1;
        for (SackTrackerEntry entry : SackTracker.getTrackedItems()) {
            entry.draw(graphics, 4, counter * Minecraft.getInstance().font.lineHeight, mouseX, mouseY);
            counter++;
        }
    }

    private List<Component> getDisplayedText() {
        List<Component> itemList = new ArrayList<>();
        List<SackTrackerEntry> trackedItems = SackTracker.getTrackedItems();
        trackedItems.forEach(entry -> {
            itemList.add(entry.getDisplayText());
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

    /// @param event
    @Override
    public boolean mouseClicked(MouseButtonEvent event) {
        super.mouseClicked(event);
        boolean used = false;
        for (SackTrackerEntry entry : SackTracker.getTrackedItems()) {
            if (entry.mouseClicked(event.x() - posX.getValue(), event.y() - posY.getValue())) {
                used = true;
                break;
            }
        }
        return used;
    }

    /// @param event
    /// @return
    @Override
    public boolean keyPressed(KeyEvent event) {
        super.keyPressed(event);
        boolean used = false;
        for (SackTrackerEntry entry : SackTracker.getTrackedItems()) {
            if (entry.selected) {
                if (entry.keyPressed(event)) {
                    used = true;
                }
                break;
            }
        }
        return used;
    }
}
