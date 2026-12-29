package beng.kung.client.features.util.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.util.TextHelper;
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
            if (KungConfig.CHAT_CHANNELS.isActivated()) {
                messageSent(message);
            }
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay && KungConfig.CHAT_CHANNELS.isActivated())
                extractCurrentChannelFromChatEcho(message.getString());
        });
    }

    public static void extractCurrentChannelFromChatEcho(String msg) {
        msg = TextHelper.cleanMessage(msg);

        Pattern activeChannelSwitchPattern = Pattern.compile("You are now in the (.+) channel");
        Matcher activeChannelSwitchMatcher = activeChannelSwitchPattern.matcher(msg);
        if (activeChannelSwitchMatcher.matches()) {
            switch (activeChannelSwitchMatcher.group(1)) {
                case "ALL" -> setChannel(Channel.ALL);
                case "GUILD" -> setChannel(Channel.GUILD);
                case "PARTY" -> setChannel(Channel.PARTY);
                case "SKYBLOCK CO-OP" -> setChannel(Channel.COOP);
                case "OFFICER" -> setChannel(Channel.OFFICER);
                default -> setChannel(Channel.ALL);
            }
        } else if (msg.contains(": ")) {
            String[] msgParts = msg.split(": ", 2);
            if (msgParts.length > 1) {
                if (!lastSentMessage.isEmpty() && msgParts[1].equals(lastSentMessage)) {
                    String playerName = Minecraft.getInstance().player.getName().getString();
                    if (msgParts[0].contains(playerName)) {
                        if (msgParts[0].startsWith("Guild > ")) {
                            setChannel(Channel.GUILD);
                        } else if (msgParts[0].startsWith("Party >")) {
                            setChannel(Channel.PARTY);
                        } else if (msgParts[0].startsWith("Co-op > ")) {
                            setChannel(Channel.COOP);
                        } else if (msgParts[0].startsWith("Officer > ")) {
                            setChannel(Channel.OFFICER);
                        } else {
                            setChannel(Channel.ALL);
                        }
                    }
                    if (msgParts[0].startsWith("To ")) {
                        playerNameForDM = TextHelper.removeRank(msgParts[0].substring(3));
                        conversationEnd = Instant.now().plusSeconds(300);
                        setChannel(Channel.DM);
                    }
                    lastSentMessage = "";
                }
            }
        } else {
            Matcher m = Pattern.compile(
                            "Opened a chat conversation with (.+) for the next 5 minutes. Use /chat a to leave")
                    .matcher(msg);
            if (m.matches()) {
                playerNameForDM = TextHelper.removeRank(m.group(1));
                conversationEnd = Instant.now().plusSeconds(300);
                setChannel(Channel.DM);
            }
        }

        Pattern automaticChannelSwitchPattern = Pattern.compile(
                "(You are not in a party and were moved to the ALL channel\\.)|(The conversation you were in expired and you have been moved back to the ALL channel\\.)");
        Matcher automaticChannelSwitchMatcher = automaticChannelSwitchPattern.matcher(msg);
        if (automaticChannelSwitchMatcher.matches()) {
            setChannel(Channel.ALL);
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

    public static void setCurrentChatChannel(Channel currentChatChannel) {
        ChatChannelReader.currentChatChannel = currentChatChannel;
    }

    public static void setPlayerNameForDM(String playerNameForDM) {
        ChatChannelReader.playerNameForDM = playerNameForDM;
    }

    public static void setConversationEnd(Instant conversationEnd) {
        ChatChannelReader.conversationEnd = conversationEnd;
    }

    private static void setChannel(Channel channel) {
        currentChatChannel = channel;
        KungConfig.save();
    }
}
