package beng.kung.client.features.util.chatEmotes;

import beng.kung.client.config.KungConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;

public class ChatEmotes {
    public static final Map<String, String> emotes = new HashMap<>();

    public static void init() {
        emotes.put("iman", "♲");
        emotes.put("ironman", "♲");

        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            if (KungConfig.CHAT_EMOTES.isActivated()) {
                for (String emoteName : emotes.keySet()) {
                    Pattern pattern = Pattern.compile("(?<!\\w)" + emoteName + "(?!\\w)");
                    Matcher matcher = pattern.matcher(message);
                    message = matcher.replaceAll(emotes.get(emoteName));
                }
            }
            return message;
        });
    }
}
