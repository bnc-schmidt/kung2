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

public class MenuRow extends AbstractWidget {
    Setting setting;
    Runnable onRightClick;
    Runnable onLeftClick;
    Identifier toggleOffSprite, toggleOnSprite, toggleKnobSprite;

    public MenuRow(int x, int y, Setting setting, Runnable onRightClick, Runnable onLeftClick) {
        super(x, y, Theme.COLUMN_WIDTH, Theme.ENTRY_HEIGHT, Component.literal(setting.getName()));
        this.setting = setting;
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
        int textWidth = this.width - 2*Theme.TEXT_PADDING;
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
                    int toggleKnobWidth = 6;
                    int padding = (height-toggleHeight)/2;
                    int toggleStartX = getX()+width-toggleWidth-padding;
                    int toggleStartY = getY()+padding;
                    if (toggle.isActivated()) {
                        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toggleOnSprite, toggleStartX, toggleStartY, toggleWidth, toggleHeight);
                        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toggleKnobSprite, toggleStartX+toggleWidth-toggleKnobWidth-1, toggleStartY+1, toggleKnobWidth, toggleKnobWidth);
                    } else {
                        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toggleOffSprite, toggleStartX, toggleStartY, toggleWidth, toggleHeight);
                        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toggleKnobSprite, toggleStartX+1, toggleStartY+1, toggleKnobWidth, toggleKnobWidth);
                    }
                    break;
                default:
                    break;
            }
            graphics.text(
                    Minecraft.getInstance().font,
                    shortenedMessage,
                    getX() + Theme.TEXT_PADDING,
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
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            onRightClick.run();
        }
    }
}
