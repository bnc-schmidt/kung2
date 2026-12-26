package beng.kung.client.features.sackTracker;

import beng.kung.client.player.Sacks;
import beng.kung.client.ui.Theme;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class SackTrackerEntry {
    public String itemName;
    public int goalAmount;
    public int x;
    public int y;

    public SackTrackerEntry(String itemName, int goalAmount) {
        this.itemName = itemName;
        this.goalAmount = goalAmount;
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        this.x = x;
        this.y = y;
        if (isMouseOver(mouseX, mouseY)) {
            graphics.fill(x - 1, y - 1, x + width(), y + height(), Theme.COLOR_WHITE_TRANSPARENT);
        }
        graphics.text(Minecraft.getInstance().font, getDisplayText(), x, y, Theme.COLOR_WHITE);
    }

    public boolean mouseClicked(double mouseX, double mouseY) {
        boolean used = false;
        if (isMouseOver(mouseX, mouseY)) {
            SackTracker.remove(this);
            used = true;
        }
        return used;
    }

    private boolean isMouseOver(double mouseX, double mouseY) {
        return (mouseX >= x && mouseX <= x + width()) && (mouseY >= y && mouseY < y + height());
    }

    public Component getDisplayText() {
        Sacks.SackItem item = Sacks.getSackMap().get(itemName);
        MutableComponent displayText = Component.empty();
        if (item != null) {
            displayText.append(item.name());
            displayText.append(Component.literal(": "));
            int col = 0;
            String stock = String.format(Locale.ROOT, "%,d", item.amount());
            if (goalAmount > -1) {
                stock += "/" + String.format(Locale.ROOT, "%,d", goalAmount);
                if (item.amount() >= goalAmount) {
                    col = Theme.COLOR_GREEN;
                } else if (item.amount() > 0) {
                    col = Theme.COLOR_ORANGE;
                } else {
                    col = Theme.COLOR_GREY;
                }
            } else {
                col = Theme.COLOR_WHITE;
            }
            displayText.append(Component.literal(stock).withColor(col));
        } else {
            displayText.append(Component.literal(itemName));
            displayText.append(Component.literal(": "));
            displayText.append(Component.literal("?").withColor(Theme.COLOR_GREY));
        }
        return displayText;
    }

    private int width() {
        return Minecraft.getInstance().font.width(getDisplayText());
    }

    private int height() {
        return Minecraft.getInstance().font.lineHeight;
    }
}
