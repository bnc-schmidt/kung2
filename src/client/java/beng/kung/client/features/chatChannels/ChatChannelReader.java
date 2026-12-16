package beng.kung.client.features.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatChannelReader {
    public static final Logger LOGGER = LoggerFactory.getLogger(ChatChannelReader.class);

    private static Channel currentChatChannel = null;
    private static String playerNameForDM = "";
    private static String lastSentMessage = "";
    private static Instant conversationEnd = null;

    public static void init() {
        ClientSendMessageEvents.CHAT.register(message -> {
            if (KungConfig.featChatChannels.isActivated()) {
                messageSent(message);
            }
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay && KungConfig.featChatChannels.isActivated())
                extractCurrentChannelFromChatEcho(message.getString());
        });
    }

    public static void extractCurrentChannelFromChatEcho(String msg) {
        msg = msg.replaceAll("§.", "");
        msg = msg.replaceFirst("\\[\\d{1,2}(:\\d\\d)+\\] ", "");

        Pattern activeChannelSwitchPattern = Pattern.compile("You are now in the (.+) channel");
        Matcher activeChannelSwitchMatcher = activeChannelSwitchPattern.matcher(msg);
        if (activeChannelSwitchMatcher.matches()) {
            switch (activeChannelSwitchMatcher.group(1)) {
                case "ALL" -> currentChatChannel = Channel.ALL;
                case "GUILD" -> currentChatChannel = Channel.GUILD;
                case "PARTY" -> currentChatChannel = Channel.PARTY;
                case "SKYBLOCK CO-OP" -> currentChatChannel = Channel.COOP;
                case "OFFICER" -> currentChatChannel = Channel.OFFICER;
                default -> currentChatChannel = Channel.ALL;
            }
        } else if (msg.contains(": ")) {
            String[] msgParts = msg.split(": ", 2);
            if (msgParts.length > 1) {
                String playerName = Minecraft.getInstance().player.getName().getString();
                if (!lastSentMessage.isEmpty() && msgParts[1].equals(lastSentMessage)) {
                    if (msgParts[0].contains(playerName)) {
                        if (msgParts[0].startsWith("Guild > ")) {
                            currentChatChannel = Channel.GUILD;
                        } else if (msgParts[0].startsWith("Party >")) {
                            currentChatChannel = Channel.PARTY;
                        } else if (msgParts[0].startsWith("Co-op > ")) {
                            currentChatChannel = Channel.COOP;
                        } else if (msgParts[0].startsWith("Officer > ")) {
                            currentChatChannel = Channel.OFFICER;
                        } else {
                            currentChatChannel = Channel.ALL;
                        }
                    }
                    if (msgParts[0].startsWith("To ")) {
                        currentChatChannel = Channel.DM;
                        playerNameForDM = msgParts[0].substring(3).replaceFirst("\\[.*\\] ", "");
                        conversationEnd = Instant.now().plusSeconds(300);
                    }
                    lastSentMessage = "";
                }
            }
        } else {
            Matcher m = Pattern.compile(
                            "Opened a chat conversation with (.+) for the next 5 minutes. Use /chat a to leave")
                    .matcher(msg);
            if (m.matches()) {
                currentChatChannel = Channel.DM;
                playerNameForDM = m.group(1).replaceFirst("\\[.*\\] ", "");
                conversationEnd = Instant.now().plusSeconds(300);
            }
        }

        Pattern automaticChannelSwitchPattern = Pattern.compile(
                "(You are not in a party and were moved to the ALL channel\\.)|(The conversation you were in expired and you have been moved back to the ALL channel\\.)");
        Matcher automaticChannelSwitchMatcher = automaticChannelSwitchPattern.matcher(msg);
        if (automaticChannelSwitchMatcher.matches()) {
            currentChatChannel = Channel.ALL;
        }
    }

    public static Channel getCurrentChatChannel() {
        return currentChatChannel;
    }

    public static String getPlayerNameForDM() {
        return playerNameForDM;
    }

    public static Instant getConversationEnd() {
        return conversationEnd;
    }

    public static void messageSent(String message) {
        lastSentMessage = message;
        if (currentChatChannel == Channel.DM) {
            conversationEnd = Instant.now().plusSeconds(300);
        }
    }
}
