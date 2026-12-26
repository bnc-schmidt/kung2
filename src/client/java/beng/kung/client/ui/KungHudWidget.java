package beng.kung.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class KungHudWidget extends AbstractWidget {
    private KungHudElement hudElement;
    private double prevX, prevY;

    public KungHudWidget(KungHudElement hudElement) {
        super(
                hudElement.getPosX(),
                hudElement.getPosY(),
                hudElement.getWidth(),
                hudElement.getHeight(),
                Component.empty());
        this.hudElement = hudElement;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        hudElement.drawTranslated(graphics, mouseX, mouseY);
        graphics.outline(getX() - 1, getY() - 1, width + 2, height + 2, Theme.COLOR_GREY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        prevX += dx;
        prevY += dy;
        hudElement.setPosX((int) prevX);
        hudElement.setPosY((int) prevY);
        setX((int) prevX);
        setY((int) prevY);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        prevX = hudElement.getPosX();
        prevY = hudElement.getPosY();
    }
}
