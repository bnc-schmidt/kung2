package beng.kung.client.ui;

import beng.kung.client.config.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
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
    boolean isWaitingForKeypress = false;
    EditBox numberEditBox = null;

    public MenuRow(
            int x,
            int y,
            Setting setting,
            int depth,
            boolean opened,
            Runnable onRightClick,
            Runnable onLeftClick,
            boolean isWaitingForKeypress) {
        super(
                x,
                y,
                Theme.COLUMN_WIDTH,
                (setting instanceof NumberSetting) ? Theme.ENTRY_HEIGHT * 2 : Theme.ENTRY_HEIGHT,
                Component.literal(setting.getName()));
        this.setting = setting;
        this.depth = depth;
        this.opened = opened;
        this.onRightClick = onRightClick;
        this.onLeftClick = onLeftClick;
        toggleOnSprite = Identifier.fromNamespaceAndPath("kung", "toggle_on");
        toggleOffSprite = Identifier.fromNamespaceAndPath("kung", "toggle_off");
        toggleKnobSprite = Identifier.fromNamespaceAndPath("kung", "toggle_knob");
        this.isWaitingForKeypress = isWaitingForKeypress;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        // Shorten text if it's too long to be displayed
        String name = getMessage().getString();
        int textWidth = Math.round((this.width - 2 * Theme.TEXT_PADDING) / KungText.factor);
        String shortenedMessage = Minecraft.getInstance().font.plainSubstrByWidth(name, textWidth);

        // Calculate text height and yOffset for vertical centering
        int verticalCenteredHeight = getY() + this.height / 2;
        if (setting instanceof NumberSetting) {
            verticalCenteredHeight -= height / 4;
        }

        if (setting instanceof Feature) {
            if (((Feature) setting).isActivated()) {
                int color = isHovered() ? Theme.COLOR_BLUE_KUNG_HOVERED : Theme.COLOR_BLUE_KUNG;
                graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, color);
            } else {
                int color = isHovered() ? Theme.COLOR_FEATURE_DEACTIVATED_HOVERED : Theme.COLOR_FEATURE_DEACTIVATED;
                graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, color);
            }
            if (isHovered()) {
                KungText.renderRunningText(graphics, this, getMessage(), Theme.TEXT_PADDING);
            } else {
                KungText.centeredText(
                        graphics,
                        Minecraft.getInstance().font,
                        shortenedMessage,
                        getX() + (Theme.COLUMN_WIDTH / 2),
                        verticalCenteredHeight,
                        Theme.COLOR_WHITE);
            }
        } else {
            int color = isHovered() ? Theme.COLOR_SETTING_HOVERED : Theme.COLOR_SETTING;
            graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, color);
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
                case KeybindSetting keybindSetting:
                    ScreenRectangle box = getKeybindSettingBox();

                    graphics.fill(box.left(), box.top(), box.right(), box.bottom(), Theme.COLOR_BLUE_KUNG);

                    Component text;
                    if (isWaitingForKeypress) {
                        if (keybindSetting.getKeyMapping().isUnbound()) {
                            text = Component.literal("> None <");
                        } else {
                            text = Component.literal("> "
                                    + keybindSetting
                                            .getKeyMapping()
                                            .getTranslatedKeyMessage()
                                            .getString() + " <");
                        }
                    } else {
                        if (keybindSetting.getKeyMapping().isUnbound()) {
                            text = Component.literal("None");
                        } else {
                            text = keybindSetting.getKeyMapping().getTranslatedKeyMessage();
                        }
                    }
                    KungText.centeredText(
                            graphics,
                            Minecraft.getInstance().font,
                            text,
                            box.left() + (box.width() / 2),
                            box.top() + (box.height() / 2),
                            Theme.COLOR_WHITE);

                    break;
                case NumberSetting numberSetting:
                    ScreenRectangle sliderBox = getSliderBoundaryBox();
                    graphics.horizontalLine(
                            sliderBox.left(),
                            sliderBox.right(),
                            sliderBox.bottom() - sliderBox.height() / 2,
                            Theme.COLOR_WHITE);
                    graphics.verticalLine(
                            (int) (sliderBox.left()
                                    + Math.clamp(
                                                    (numberSetting.getValue() - numberSetting.getMinimum() * 1f)
                                                            / (numberSetting.getMaximum() - numberSetting.getMinimum()),
                                                    0,
                                                    1)
                                            * (sliderBox.right() - sliderBox.left())),
                            sliderBox.top(),
                            sliderBox.bottom(),
                            Theme.COLOR_WHITE);
                    break;
                default:
                    break;
            }
            if (!setting.getChildren().isEmpty()) {
                String arrow = opened ? "▼" : "▶";
                KungText.text(
                        graphics,
                        Minecraft.getInstance().font,
                        arrow,
                        getX() + Theme.TEXT_PADDING + depth * Theme.INDENTATION_DISTANCE,
                        verticalCenteredHeight,
                        Theme.COLOR_TEXT_SETTING);
            }
            KungText.text(
                    graphics,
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
                onLeftClick.run();
            } else if (setting instanceof KeybindSetting keybindSetting) {
                if (getKeybindSettingBox().containsPoint((int) event.x(), (int) event.y())) {
                    // swap keybinds
                    onLeftClick.run();
                }
            } else if (setting instanceof NumberSetting numberSetting) {
                if (getSliderBoundaryBox().containsPoint((int) event.x(), (int) event.y()))
                    setSliderValueFromMouse(event.x());
            }
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT
                && !setting.getChildren().isEmpty()) {
            onRightClick.run();
        }
    }

    @Override
    public void onDrag(MouseButtonEvent event, double dx, double dy) {
        setSliderValueFromMouse(event.x());
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (setting instanceof NumberSetting) {
            if (getNumberSettingEditBoxBoundary().containsPoint((int) mouseX, (int) mouseY)) {
                return false;
            }
        }
        return super.isMouseOver(mouseX, mouseY);
    }

    public void setEditBox(EditBox editBox) {
        this.numberEditBox = editBox;
    }

    private ScreenRectangle getKeybindSettingBox() {
        int boxWidth = 30;
        return new ScreenRectangle(getX() + width - boxWidth - Theme.TEXT_PADDING, getY() + 1, boxWidth, height - 2);
    }

    private ScreenRectangle getSliderBoundaryBox() {
        return new ScreenRectangle(
                getX() + Theme.TEXT_PADDING,
                (int) (getY() + (height * 0.75) - Theme.TEXT_PADDING),
                width - Theme.TEXT_PADDING * 2,
                Theme.TEXT_PADDING * 2);
    }

    public ScreenRectangle getNumberSettingEditBoxBoundary() {
        return new ScreenRectangle(getX() + getWidth() - Theme.TEXT_PADDING - 30, getY() + 1, 30, getHeight() / 2 - 2);
    }

    private void setSliderValueFromMouse(double mouseX) {
        if (setting instanceof NumberSetting ns) {
            ScreenRectangle sliderBox = getSliderBoundaryBox();
            float sliderPercentage = ((float) mouseX - sliderBox.left()) / (sliderBox.right() - sliderBox.left());
            double sliderValue = Math.clamp(
                    ns.getMinimum() + (ns.getMaximum() - ns.getMinimum()) * sliderPercentage,
                    ns.getMinimum(),
                    ns.getMaximum());
            ns.setValue(sliderValue);
            numberEditBox.setValue(ns.getValueString());
        }
    }
}
