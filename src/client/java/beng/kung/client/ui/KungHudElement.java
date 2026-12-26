package beng.kung.client.ui;

import beng.kung.client.config.NumberSetting;
import beng.kung.client.config.ToggleSetting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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

    public abstract void draw(GuiGraphicsExtractor graphics);

    public abstract boolean isVisible();

    public boolean showInInventory() {
        return showInInventory;
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public void drawTranslated(GuiGraphicsExtractor graphics) {
        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        matrix.translate(getPosX(), getPosY());
        draw(graphics);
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
}
