package beng.kung.client;

import beng.kung.client.config.Channel;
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
    private static final Queue<MessageRequest> RESPONSE_BUFFER = new ArrayDeque<>();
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
            if (!RESPONSE_BUFFER.isEmpty()) {
                MessageRequest nextElement = RESPONSE_BUFFER.peek();
                MessageRequest firstElement = nextElement;
                do {
                    nextElement = RESPONSE_BUFFER.poll();
                    if (currentTick - nextElement.getTimeRequested() >= nextElement.getChannelRequested().tickDelay
                            && currentTick - lastSentTick >= nextElement.getChannelRequested().tickDelay) {
                        Minecraft.getInstance().player.connection.sendCommand(nextElement.getMessageRequested());
                        lastSentTick = currentTick;
                        if (firstElement == nextElement) {
                            firstElement = RESPONSE_BUFFER.peek();
                        }
                    } else {
                        RESPONSE_BUFFER.add(nextElement);
                    }
                    if (!RESPONSE_BUFFER.isEmpty()) {
                        nextElement = RESPONSE_BUFFER.peek();
                    }
                } while (!RESPONSE_BUFFER.isEmpty() && firstElement != nextElement);
            }
        } catch (Exception e) {
            LOGGER.error("Exception while ticking in KungChatter. ", e);
        }
    }

    public static void sendMessageInChannel(String message, Channel channel, String recipient) {
        RESPONSE_BUFFER.add(new MessageRequest(
                channel.sendCommand + recipient + MOD_PREFIX + message, ServerTicks.getTicks(), channel));
    }

    public static void sendSystemMessage(String message, String associatedFeature) {
        Minecraft.getInstance()
                .gui
                .hud
                .getChat()
                .addClientSystemMessage(Component.literal("[Kung " + associatedFeature + "] " + message));
    }
}
