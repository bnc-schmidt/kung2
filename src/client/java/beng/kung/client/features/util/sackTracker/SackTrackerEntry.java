package beng.kung.client.features.util.sackTracker;

import beng.kung.client.player.Sacks;
import beng.kung.client.ui.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SackTrackerEntry {
    private static final Logger LOGGER = LoggerFactory.getLogger(SackTrackerEntry.class);
    public String itemName;
    public int goalAmount;
    public int x;
    public int y;
    public boolean selected = false;
    private double prevMouseX = -10000;
    private double prevMouseY = -10000;

    public SackTrackerEntry(String itemName, int goalAmount) {
        this.itemName = itemName;
        this.goalAmount = goalAmount;
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        this.x = x;
        this.y = y;
        if (isHoveredOrSelected(mouseX, mouseY)) {
            graphics.fill(x - 1, y - 1, x + width(), y + height(), Theme.COLOR_WHITE_TRANSPARENT);
        }
        graphics.text(Minecraft.getInstance().font, getDisplayText(), x, y, Theme.COLOR_WHITE);
    }

    public boolean mouseClicked(double mouseX, double mouseY) {
        boolean used = false;
        if (isHoveredOrSelected(mouseX, mouseY)) {
            SackTracker.remove(this);
            used = true;
        }
        return used;
    }

    public boolean keyPressed(KeyEvent event) {
        boolean used = false;
        if (selected) {
            InputConstants.Key key = InputConstants.getKey(event);
            try {
                if (key.getNumericKeyValue().isEmpty()) {
                    if (event.key() == InputConstants.KEY_BACKSPACE) {
                        String numberString = goalAmount + "";
                        if (event.hasControlDown()) {
                            goalAmount = -1;
                        } else {
                            if (numberString.length() == 1) {
                                goalAmount = -1;
                            } else if (goalAmount != -1) {
                                goalAmount = Integer.parseInt(numberString.substring(0, numberString.length() - 1));
                            }
                        }
                        used = true;
                    } else if (event.key() == InputConstants.KEY_V && event.hasControlDown()) {
                        goalAmount = Integer.parseInt(Minecraft.getInstance()
                                .keyboardHandler
                                .getClipboard()
                                .replace(",", "")
                                .trim());
                        used = true;
                    }
                } else {
                    int number = key.getNumericKeyValue().getAsInt();
                    if (goalAmount == -1) {
                        goalAmount = number;
                    } else {
                        goalAmount = Integer.parseInt(goalAmount + "" + (number + ""));
                    }
                    used = true;
                }
            } catch (Exception e) {
                LOGGER.error("Exception when using keyinput on sack tracker", e);
            }
        }
        if (used) {
            SackTracker.saveTrackedItems();
        }
        return used;
    }

    private boolean isHoveredOrSelected(double mouseX, double mouseY) {
        boolean hovered = (mouseX >= x && mouseX <= x + width()) && (mouseY >= y && mouseY < y + height());
        if (hovered) {
            selected = true;
        } else {
            if (!(mouseX == prevMouseX && mouseY == prevMouseY)) {
                selected = false;
            }
        }
        prevMouseX = mouseX;
        prevMouseY = mouseY;
        return selected;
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
