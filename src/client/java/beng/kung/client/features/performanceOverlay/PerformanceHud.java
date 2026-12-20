package beng.kung.client.features.performanceOverlay;

import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.Theme;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class PerformanceHud extends KungHudElement {
    private int ping;
    private int fps;
    private double tps;
    private Instant lastRefresh;

    public PerformanceHud() {
        super(KungConfig.PERFORMANCE_HUD, KungConfig.PERFORMANCE_HUD_POS_X, KungConfig.PERFORMANCE_HUD_POS_Y);
    }

    private void fetchPerformanceData() {
        if (lastRefresh == null
                || Duration.between(lastRefresh, Instant.now()).toMillis()
                        >= (KungConfig.PERFORMANCE_REFRESH_RATE.getValue() * 50)) {
            lastRefresh = Instant.now();
            ping = PerformanceTracker.getPing();
            fps = PerformanceTracker.getFps();
            tps = PerformanceTracker.getTps();
        }
    }

    /// @param graphics
    @Override
    public void draw(GuiGraphicsExtractor graphics) {
        fetchPerformanceData();
        MutableComponent text = getText();
        graphics.text(Minecraft.getInstance().font, text, 0, 0, Theme.COLOR_WHITE);
    }

    /// @return
    @Override
    public boolean isVisible() {
        return isEnabled();
    }

    /// @return
    @Override
    public int getWidth() {
        return Minecraft.getInstance().font.width(getText());
    }

    /// @return
    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    private MutableComponent getText() {
        MutableComponent text = Component.empty();
        text.append(Component.literal("Tps: " + String.format(Locale.ROOT, "%.1f", tps) + " ")
                .withColor(Theme.COLOR_LIGHT_BLUE));
        text.append(Component.literal("Fps: " + fps + " ").withColor(Theme.COLOR_GREEN));
        text.append(Component.literal("Ping: " + ping + " ").withColor(Theme.COLOR_ORANGE));
        return text;
    }
}
