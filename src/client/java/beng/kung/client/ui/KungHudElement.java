package beng.kung.client.ui;

import beng.kung.client.config.NumberSetting;
import beng.kung.client.config.ToggleSetting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.joml.Matrix3x2fStack;

public abstract class KungHudElement {
    protected NumberSetting posX, posY;
    protected ToggleSetting parent;
    protected boolean showInInventory = false;

    public KungHudElement(ToggleSetting parentSetting, NumberSetting settingPosX, NumberSetting settingPosY) {
        posX = settingPosX;
        posY = settingPosY;
        parent = parentSetting;
    }

    public KungHudElement(
            ToggleSetting parentSetting,
            NumberSetting settingPosX,
            NumberSetting settingPosY,
            boolean showInInventory) {
        this(parentSetting, settingPosX, settingPosY);
        this.showInInventory = showInInventory;
    }

    public abstract void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    public abstract boolean isVisible();

    public boolean showInInventory() {
        return showInInventory;
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public void drawTranslated(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        matrix.translate(getPosX(), getPosY());
        draw(graphics, mouseX - getPosX(), mouseY - getPosY());
        matrix.popMatrix();
    }

    public int getPosX() {
        return (int) Math.round(posX.getValue());
    }

    public int getPosY() {
        return (int) Math.round(posY.getValue());
    }

    public boolean isEnabled() {
        ToggleSetting tempParent = parent;
        boolean isActivated = (tempParent != null) && tempParent.isActivated();
        if (tempParent != null && tempParent.getParent() != null) {
            do {
                tempParent = tempParent.getParent();
                if (!tempParent.isActivated()) {
                    isActivated = false;
                }
            } while (isActivated && tempParent.getParent() != null);
        }
        return isActivated;
    }

    public void setPosX(int newX) {
        posX.setValue(newX);
    }

    public void setPosY(int newY) {
        posY.setValue(newY);
    }

    public boolean mouseClicked(MouseButtonEvent event) {
        return false;
    }

    public boolean keyPressed(KeyEvent event) {
        return false;
    }
}
