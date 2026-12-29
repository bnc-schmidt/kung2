package beng.kung.client.features.util.ragTimer;

import beng.kung.client.ServerTicks;
import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.KungText;
import beng.kung.client.ui.Theme;
import beng.kung.client.util.ItemHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RagTimerHud extends KungHudElement {
    private static final Logger LOGGER = LoggerFactory.getLogger(RagTimerHud.class);

    public RagTimerHud() {
        super(KungConfig.RAG_TIMER, KungConfig.RAG_TIMER_POS_X, KungConfig.RAG_TIMER_POS_Y);
    }

    /// @param graphics
    /// @param mouseX
    /// @param mouseY
    @Override
    public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean casting = false;
        boolean active = false;
        boolean cooldown = false;
        long deltaTicks = ServerTicks.getTicks() - RagTimer.startCastTick;
        if (deltaTicks <= 60) {
            if (!RagTimer.cancelled
                    && !ItemHelper.getItemID(Minecraft.getInstance().player.getMainHandItem())
                            .equals("RAGNAROCK_AXE")) {
                RagTimer.cancelRag();
            }
            if (RagTimer.cancelled) {
                cooldown = true;
            } else {
                casting = true;
            }
        } else if (deltaTicks <= 260) {
            if (RagTimer.cancelled) {
                cooldown = true;
            } else {
                active = true;
            }
        } else if (deltaTicks <= 400) {
            cooldown = true;
        } else {
            RagTimer.cancelled = false;
        }
        if (casting || active || cooldown) {
            graphics.fill(0, 0, getWidth(), getHeight(), Theme.COLOR_RAG_BACKGROUND);
            int barX = 6;
            int barY = 17;
            int barW = 108;
            int barH = 6;
            graphics.outline(barX - 1, barY - 1, barW + 2, barH + 2, Theme.COLOR_RAG_BAR_OUTLINE);
            graphics.fill(barX, barY, barX + barW, barY + barH, Theme.COLOR_RAG_BAR);
            int textX = 6;
            int textY = 8;
            MutableComponent ticksLeft = Component.empty();
            String phase = "";
            int ticksLeftAmount = 0;
            int color = 0;
            float barFilledAmount = 0;
            if (casting) {
                phase = "Casting...";
                color = Theme.COLOR_ORANGE;
                ticksLeftAmount = (int) (60 - deltaTicks);
                barFilledAmount = deltaTicks / 60f;
            } else if (active) {
                phase = "Active...";
                color = Theme.COLOR_RED;
                ticksLeftAmount = (int) (260 - deltaTicks);
                barFilledAmount = 1 - (deltaTicks - 60) / 200f;
            } else if (cooldown) {
                phase = "On Cooldown...";
                color = Theme.COLOR_LIGHT_BLUE;
                ticksLeftAmount = (int) (400 - deltaTicks);
                int cooldownStart = RagTimer.cancelled ? (int) (RagTimer.cancelledTick - RagTimer.startCastTick) : 260;
                barFilledAmount = 1 - (deltaTicks - cooldownStart) / (400f - cooldownStart);
            }
            KungText.text(graphics, Minecraft.getInstance().font, Component.literal(phase), textX, textY, color);
            ticksLeft.append(Component.literal(ticksLeftAmount + ""));
            KungText.text(
                    graphics,
                    Minecraft.getInstance().font,
                    ticksLeft,
                    getWidth() - (int) (Minecraft.getInstance().font.width(ticksLeft) * KungText.factor) - textX,
                    textY,
                    Theme.COLOR_WHITE);
            graphics.fill(barX, barY, barX + ((int) (barW * barFilledAmount)), barY + barH, color);
        }
    }

    /// @return
    @Override
    public boolean isVisible() {
        return isEnabled();
    }

    /// @return
    @Override
    public int getWidth() {
        return 120;
    }

    /// @return
    @Override
    public int getHeight() {
        return 28;
    }
}
