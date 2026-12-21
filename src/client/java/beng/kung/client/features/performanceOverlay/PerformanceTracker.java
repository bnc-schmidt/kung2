package beng.kung.client.features.performanceOverlay;

import beng.kung.client.ServerTicks;
import beng.kung.client.config.KungConfig;
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.util.Util;

public class PerformanceTracker {
    private static double tps = 0;
    private static volatile int ping = 0;
    private static ArrayDeque<TpsPoll> tpsPolls = new ArrayDeque<>();
    private static double worstTps = 20;
    private static AtomicInteger worstPing = new AtomicInteger(0);
    private static int worstFps = 100000;

    private static ArrayDeque<PerformanceInstance> performanceHistory = new ArrayDeque<>();

    public record PerformanceInstance(double tps, int ping, int fps, long millis) {}

    private record TpsPoll(long serverTicks, long millis) {}

    public PerformanceTracker() {}

    public static int getFps() {
        return Minecraft.getInstance().getFps();
    }

    public static int getPing() {
        return ping;
    }

    public static double getTps() {
        TpsPoll prev = tpsPolls.peekFirst();
        TpsPoll now = tpsPolls.peekLast();
        tps = (now != null && prev != null && now != prev)
                ? (now.serverTicks - prev.serverTicks) / ((now.millis - prev.millis) / 1000.0)
                : 0;
        return Math.min(20, tps);
    }

    public static PerformanceInstance getPerformance() {
        return new PerformanceInstance(getTps(), getPing(), getFps(), Util.getMillis());
    }

    public static ArrayDeque<PerformanceInstance> getPerformanceHistory() {
        return performanceHistory;
    }

    public static void pingResponse(long time) {
        ping = (int) (Util.getMillis() - time);
        if (ping > worstPing.get()) worstPing.set(ping);
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (KungConfig.PERFORMANCE_HUD.isActivated()) {
                // TPS
                tpsPolls.addLast(new TpsPoll(ServerTicks.getTicks(), Util.getMillis()));
                while ((Util.getMillis() - tpsPolls.peekFirst().millis) > 1000) {
                    tpsPolls.poll();
                }

                // PING
                ServerboundPingRequestPacket pingPacket = new ServerboundPingRequestPacket(Util.getMillis());
                if (Minecraft.getInstance().getConnection() != null) {
                    Minecraft.getInstance().getConnection().send(pingPacket);
                }
                if (getTps() < worstTps) worstTps = getTps();
                if (getFps() < worstFps) worstFps = getFps();
                if (performanceHistory.isEmpty() || (Util.getMillis() - performanceHistory.peekLast().millis) >= 250) {
                    int temp = worstPing.getAndSet(0);
                    performanceHistory.add(
                            new PerformanceInstance(worstTps, (temp == 0) ? ping : temp, worstFps, Util.getMillis()));
                    worstTps = 20;
                    worstFps = 100000;
                }
                while (performanceHistory.size() >= 120) {
                    performanceHistory.poll();
                }
            }
        });
    }
}
