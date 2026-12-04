package beng.kung.client.ui;

import beng.kung.client.config.Feature;
import beng.kung.client.config.Setting;
import beng.kung.client.config.ToggleSetting;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class MenuRow extends AbstractWidget {
    Setting setting;
    Runnable onRightClick;
    Runnable onLeftClick;
    Identifier toggleOffSprite, toggleOnSprite, toggleKnobSprite;
    int depth;
    boolean opened = false;

    public MenuRow(
            int x, int y, Setting setting, int depth, boolean opened, Runnable onRightClick, Runnable onLeftClick) {
        super(x, y, Theme.COLUMN_WIDTH, Theme.ENTRY_HEIGHT, Component.literal(setting.getName()));
        this.setting = setting;
        this.depth = depth;
        this.opened = opened;
        this.onRightClick = onRightClick;
        this.onLeftClick = onLeftClick;
        toggleOnSprite = Identifier.fromNamespaceAndPath("kung", "toggle_on");
        toggleOffSprite = Identifier.fromNamespaceAndPath("kung", "toggle_off");
        toggleKnobSprite = Identifier.fromNamespaceAndPath("kung", "toggle_knob");
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        // Shorten text if it's too long to be displayed
        String name = getMessage().getString();
        int textWidth = this.width - 2 * Theme.TEXT_PADDING;
        String shortenedMessage = Minecraft.getInstance().font.plainSubstrByWidth(name, textWidth);

        // Calculate text height and yOffset for vertical centering
        int lineHeight = Minecraft.getInstance().font.lineHeight;
        int verticalCenteredHeight = getY() + (this.height - lineHeight) / 2 + 1;

        if (setting instanceof Feature) {
            if (((Feature) setting).isActivated())
                graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, Theme.COLOR_FEATURE_ACTIVATED);
            else
                graphics.fill(
                        getX(), getY(), getX() + this.width, getY() + this.height, Theme.COLOR_FEATURE_DEACTIVATED);
            if (isHovered()) {
                extractScrollingStringOverContents(
                        graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE),
                        getMessage(),
                        Theme.TEXT_PADDING);
            } else {
                graphics.centeredText(
                        Minecraft.getInstance().font,
                        shortenedMessage,
                        getX() + (Theme.COLUMN_WIDTH / 2),
                        verticalCenteredHeight,
                        Theme.COLOR_TEXT_PLAIN);
            }
        } else {
            graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, Theme.COLOR_SETTING);
            switch (setting) {
                case ToggleSetting toggle:
                    int toggleWidth = 16;
                    int toggleHeight = 8;
                    int knobDiameter = 6;
                    int padding = (height - toggleHeight) / 2;
                    int toggleStartX = getX() + width - toggleWidth - padding;
                    int toggleStartY = getY() + padding;
                    int knobLeftX = toggleStartX + 1;
                    int knobRightX = toggleStartX + toggleWidth - knobDiameter - 1;
                    int knobY = toggleStartY + 1;
                    long timeDifference = Util.getMillis() - toggle.getTimestamp();
                    int animationTime = 100;

                    // knob animation
                    int knobX;
                    float progress = Math.min(1, timeDifference / ((float) animationTime));
                    progress = progress * progress * (3 - 2 * progress);
                    int distance = (toggleWidth - knobDiameter - 2);
                    if (toggle.isActivated()) knobX = Math.round(knobLeftX + distance * progress);
                    else knobX = Math.round(knobRightX - distance * progress);

                    // drawing the toggle without knob
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            toggleOffSprite,
                            toggleStartX,
                            toggleStartY,
                            toggleWidth,
                            toggleHeight);
                    // scissor makes the background slide along with the knob
                    if (toggle.isActivated()) {
                        graphics.enableScissor(
                                toggleStartX,
                                toggleStartY,
                                Math.round(toggleStartX + toggleWidth * progress),
                                toggleStartY + toggleHeight);
                    } else {
                        graphics.enableScissor(
                                toggleStartX,
                                toggleStartY,
                                Math.round(toggleStartX + toggleWidth * (1 - progress)),
                                toggleStartY + toggleHeight);
                    }
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            toggleOnSprite,
                            toggleStartX,
                            toggleStartY,
                            toggleWidth,
                            toggleHeight);
                    graphics.disableScissor();

                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED, toggleKnobSprite, knobX, knobY, knobDiameter, knobDiameter);
                    break;
                default:
                    break;
            }
            if (!setting.getChildren().isEmpty()) {
                String arrow = opened ? "▼" : "▶";
                graphics.text(
                        Minecraft.getInstance().font,
                        arrow,
                        getX() + Theme.TEXT_PADDING + depth * Theme.INDENTATION_DISTANCE,
                        verticalCenteredHeight,
                        Theme.COLOR_TEXT_SETTING);
            }
            graphics.text(
                    Minecraft.getInstance().font,
                    shortenedMessage,
                    getX()
                            + Theme.TEXT_PADDING
                            + depth * Theme.INDENTATION_DISTANCE
                            + (setting.getChildren().isEmpty() ? 0 : Theme.INDENTATION_DISTANCE),
                    verticalCenteredHeight,
                    Theme.COLOR_TEXT_SETTING);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        return;
    }

    @Override
    protected boolean isValidClickButton(final MouseButtonInfo buttonInfo) {
        return buttonInfo.button() == InputConstants.MOUSE_BUTTON_LEFT
                || buttonInfo.button() == InputConstants.MOUSE_BUTTON_RIGHT;
    }

    @Override
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            if (setting instanceof ToggleSetting toggleSetting) {
                toggleSetting.toggle();
            }
            onLeftClick.run();
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT
                && !setting.getChildren().isEmpty()) {
            onRightClick.run();
        }
    }
}
