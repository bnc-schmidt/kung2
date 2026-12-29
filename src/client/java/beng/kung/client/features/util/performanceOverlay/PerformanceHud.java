package beng.kung.client.features.util.performanceOverlay;

import beng.kung.client.config.KungConfig;
import beng.kung.client.config.ToggleSetting;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.Theme;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class PerformanceHud extends KungHudElement {
    private Instant lastRefresh;
    private PerformanceTracker.PerformanceInstance performanceInstance;

    public PerformanceHud() {
        super(KungConfig.PERFORMANCE_HUD, KungConfig.PERFORMANCE_HUD_POS_X, KungConfig.PERFORMANCE_HUD_POS_Y);
    }

    private void fetchPerformanceData() {
        if (lastRefresh == null
                || Duration.between(lastRefresh, Instant.now()).toMillis()
                        >= (KungConfig.PERFORMANCE_REFRESH_RATE.getValue() * 50)) {
            lastRefresh = Instant.now();
            performanceInstance = PerformanceTracker.getPerformance();
        }
    }

    /// @param graphics
    @Override
    public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        fetchPerformanceData();
        MutableComponent text = getText();
        graphics.text(Minecraft.getInstance().font, text, 0, 0, Theme.COLOR_WHITE);

        int width = 120;
        int height = 24;
        int startX = 22;
        int farRightX = startX + width;
        int startY = 12;

        double tpsMin = 10;
        int fpsMax = -1;
        int fpsMin = 10000000;
        int pingMax = -1;
        ArrayDeque<PerformanceTracker.PerformanceInstance> data = PerformanceTracker.getPerformanceHistory();
        int pingSum = 0;
        for (PerformanceTracker.PerformanceInstance pi : data) {
            if (fpsMax < pi.fps()) {
                fpsMax = Math.max(pi.fps(), 60);
            }
            if (fpsMin > pi.fps()) {
                fpsMin = pi.fps();
            }
            if (pingMax < pi.ping()) {
                pingMax = pi.ping();
            }
            if (tpsMin > pi.tps()) {
                tpsMin = pi.tps();
            }
            pingSum += pi.ping();
        }
        pingMax = Math.max(pingMax, (int) (2 * (1.0 * pingSum / data.size())));
        pingMax = Math.max((int) (Math.ceil(pingMax / 50.0)) * 50, 50);
        fpsMin = Math.min(fpsMax - 10, fpsMin);

        for (ToggleSetting graph :
                new ToggleSetting[] {KungConfig.GRAPH_TPS, KungConfig.GRAPH_FPS, KungConfig.GRAPH_PING}) {
            if (KungConfig.GRAPHS.isActivated() && graph.isActivated()) {
                String topNumber = "";
                String bottomNumber = "0";
                int col = 0;
                if (graph == KungConfig.GRAPH_FPS) {
                    topNumber = fpsMax + "";
                    bottomNumber = fpsMin + "";
                    col = Theme.COLOR_GREEN;
                } else if (graph == KungConfig.GRAPH_TPS) {
                    topNumber = "20";
                    bottomNumber = ((int) tpsMin) + "";
                    col = Theme.COLOR_LIGHT_BLUE;
                } else if (graph == KungConfig.GRAPH_PING) {
                    topNumber = pingMax + "";
                    col = Theme.COLOR_ORANGE;
                }
                graphics.text(
                        Minecraft.getInstance().font,
                        Component.literal(topNumber),
                        startX - (Minecraft.getInstance().font.width(topNumber)) - 1,
                        startY,
                        col);
                graphics.text(
                        Minecraft.getInstance().font,
                        Component.literal(bottomNumber),
                        startX - (Minecraft.getInstance().font.width(bottomNumber)) - 1,
                        startY + height - Minecraft.getInstance().font.lineHeight,
                        col);

                graphics.fill(startX, startY, farRightX, startY + height, Theme.COLOR_BLACK_TRANSPARENT);

                double prevY = 0;
                int index = data.size();
                for (PerformanceTracker.PerformanceInstance pi : data) {
                    double dataX = farRightX - (index / 120d) * width;
                    index--;
                    double dataY = startY + height - 1;
                    double percentage = 0;
                    if (graph == KungConfig.GRAPH_FPS) {
                        percentage = 1.0 * (pi.fps() - fpsMin) / (fpsMax - fpsMin);
                        percentage = (fpsMax - fpsMin) == 0 ? 0 : percentage;
                    } else if (graph == KungConfig.GRAPH_TPS) {
                        percentage = (pi.tps() - tpsMin) / (20.0 - tpsMin);
                    } else if (graph == KungConfig.GRAPH_PING) {
                        percentage = 1.0 * pi.ping() / pingMax;
                    }
                    dataY -= (height - 2) * Math.min(percentage, 1);
                    if (prevY == 0) prevY = dataY + 1;
                    graphics.fill(
                            (int) dataX,
                            (int) prevY + (prevY > dataY ? 1 : 0),
                            (int) dataX + 1,
                            (int) dataY + 1 + (prevY > dataY ? -1 : 0),
                            col);
                    prevY = dataY;
                }
                startY += height + 2;
            }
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
        int width = 0;
        for (ToggleSetting graph :
                new ToggleSetting[] {KungConfig.GRAPH_FPS, KungConfig.GRAPH_TPS, KungConfig.GRAPH_PING}) {
            if (graph.isActivated()) {
                width += 20;
                break;
            }
        }
        width += Minecraft.getInstance().font.width(getText());
        return width;
    }

    /// @return
    @Override
    public int getHeight() {
        int height = 0;
        for (ToggleSetting graph :
                new ToggleSetting[] {KungConfig.GRAPH_FPS, KungConfig.GRAPH_TPS, KungConfig.GRAPH_PING}) {
            if (graph.isActivated()) {
                height += 25;
            }
        }
        if (height > 0) height += 20;
        height += Minecraft.getInstance().font.lineHeight;
        return height;
    }

    private MutableComponent getText() {
        MutableComponent text = Component.empty();
        if (KungConfig.SHOW_TPS.isActivated()) {
            text.append(Component.literal("Tps: " + String.format(Locale.ROOT, "%.1f", performanceInstance.tps()) + " ")
                    .withColor(Theme.COLOR_LIGHT_BLUE));
        }
        if (KungConfig.SHOW_FPS.isActivated()) {
            text.append(
                    Component.literal("Fps: " + performanceInstance.fps() + " ").withColor(Theme.COLOR_GREEN));
        }
        if (KungConfig.SHOW_PING.isActivated()) {
            text.append(Component.literal("Ping: " + performanceInstance.ping() + "ms")
                    .withColor(Theme.COLOR_ORANGE));
        }
        return text;
    }
}
