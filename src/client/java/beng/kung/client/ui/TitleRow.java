package beng.kung.client.ui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class TitleRow extends AbstractWidget {

    public TitleRow(int x, int y, String name) {
        super(
                x,
                y,
                Theme.COLUMN_WIDTH,
                Theme.TITLE_HEIGHT,
                Component.literal(name).withStyle(ChatFormatting.BOLD));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, Theme.COLOR_FEATURE_DEACTIVATED);
        graphics.centeredText(
                Minecraft.getInstance().font,
                getMessage(),
                getX() + (Theme.COLUMN_WIDTH / 2),
                getY() + Theme.TEXT_PADDING,
                Theme.COLOR_FEATURE_ACTIVATED);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        return;
    }
}
