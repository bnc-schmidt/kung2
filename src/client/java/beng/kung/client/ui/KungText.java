package beng.kung.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public class KungText {
    public static float factor = (float) Theme.FONT_SIZE_FEATURES / Minecraft.getInstance().font.lineHeight;

    public static void centeredText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        matrix.translate((float) x, y - (Theme.FONT_SIZE_FEATURES / 2f));
        matrix.scale(factor);
        graphics.centeredText(font, text, 0, 0, color);
        matrix.popMatrix();
    }

    public static void centeredText(GuiGraphicsExtractor graphics, Font font, String str, int x, int y, int color) {
        centeredText(graphics, font, Component.literal(str), x, y, color);
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        matrix.translate((float) x, y - (Theme.FONT_SIZE_FEATURES / 2f));
        matrix.scale(factor);
        graphics.text(font, text, 0, 0, color);
        matrix.popMatrix();
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, String str, int x, int y, int color) {
        text(graphics, font, Component.literal(str), x, y, color);
    }

    public static void renderRunningText(
            GuiGraphicsExtractor graphics, AbstractWidget widget, Component text, int padding) {
        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        int w = widget.getWidth();
        int h = widget.getHeight();
        matrix.translate(widget.getX() + w / 2f, widget.getY() + h / 2f - Theme.FONT_SIZE_FEATURES / 2f);
        matrix.scale(factor);
        graphics.textRendererForWidget(widget, GuiGraphicsExtractor.HoveredTextEffects.NONE)
                .acceptScrollingWithDefaultCenter(
                        text, Math.round(-w / 2f + padding / factor), Math.round(w / 2f - padding / factor), -2, 9);
        matrix.popMatrix();
    }
}
