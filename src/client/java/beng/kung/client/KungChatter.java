package beng.kung.client;

import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KungChatter {
    private static final Logger LOGGER = LoggerFactory.getLogger(KungChatter.class);

    private static final String MOD_PREFIX = "[Kung] ";
    public static final String ALL_CHAT = "ac ";
    public static final String PARTY_CHAT = "pc ";
    public static final String GUILD_CHAT = "gc ";
    public static final String COOP_CHAT = "cc ";
    public static final String OFFICER_CHAT = "oc ";
    private static final Queue<String[]> RESPONSE_BUFFER = new ArrayDeque<>();
    private static long lastSentTick;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerTicks.onTick();
        });
    }

    private static void tick() {
        try {
            long currentTick = ServerTicks.getTicks();
            if (currentTick - lastSentTick >= 20) {
                if (!RESPONSE_BUFFER.isEmpty()) {
                    String[] nextElement = RESPONSE_BUFFER.poll();
                    if (nextElement[0].equals("command"))
                        Minecraft.getInstance().player.connection.sendCommand(nextElement[1]);
                    else if (nextElement[0].equals("chat"))
                        Minecraft.getInstance().player.connection.sendChat(nextElement[1]);
                    lastSentTick = currentTick;
                }
            }
        } catch (Exception e) {
            LOGGER.error("Exception while ticking in KungChatter. ", e);
        }
    }

    public static void sendMessageInChannel(String message, String channel) {
        RESPONSE_BUFFER.add(new String[] {"command", channel + MOD_PREFIX + message});
    }

    public static void sendMessage(String message) {
        RESPONSE_BUFFER.add(new String[] {"chat", MOD_PREFIX + message});
    }

    public static void sendSystemMessage(String message, String associatedFeature) {
        Minecraft.getInstance()
                .gui
                .hud
                .getChat()
                .addClientSystemMessage(Component.literal("[Kung " + associatedFeature + "] " + message));
    }
}
