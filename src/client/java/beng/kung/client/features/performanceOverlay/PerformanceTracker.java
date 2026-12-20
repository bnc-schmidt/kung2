package beng.kung.client.features.performanceOverlay;

import beng.kung.client.ServerTicks;
import beng.kung.client.config.KungConfig;
import java.util.ArrayDeque;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.util.Util;

public class PerformanceTracker {
    private static double tps = 0;
    private static volatile int ping = 0;
    private static ArrayDeque<TpsPoll> tpsPolls = new ArrayDeque<>();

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
        return tps;
    }

    public static void pingResponse(long time) {
        ping = (int) (Util.getMillis() - time);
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
            }
        });
    }
}
