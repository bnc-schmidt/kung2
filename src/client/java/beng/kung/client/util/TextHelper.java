package beng.kung.client.util;

import beng.kung.client.Channel;
import java.util.regex.Pattern;

public class TextHelper {
    public static final Pattern COLOR_CODE = Pattern.compile("§.");
    public static final Pattern TIME_STAMP = Pattern.compile("\\[\\d{1,2}(:\\d\\d)+\\] ");
    public static final Pattern RANK = Pattern.compile("\\[.*\\] ");

    public static String cleanMessage(String message) {
        return TIME_STAMP.matcher(COLOR_CODE.matcher(message).replaceAll("")).replaceFirst("");
    }

    public static String removeRank(String message) {
        return RANK.matcher(message).replaceAll("");
    }

    public static Channel getChannel(String message) {
        message = cleanMessage(message);
        String[] splitMessage = message.split(": ");

        if (splitMessage.length > 1) {
            if (splitMessage[0].startsWith("Guild > ")) {
                return Channel.GUILD;
            } else if (splitMessage[0].startsWith("Party > ")) {
                return Channel.PARTY;
            } else if (splitMessage[0].startsWith("From ") || splitMessage[0].startsWith("To ")) {
                return Channel.DM;
            } else if (splitMessage[0].startsWith("Co-op > ")) {
                return Channel.COOP;
            } else if (splitMessage[0].startsWith("Officer > ")) {
                return Channel.OFFICER;
            } else {
                return Channel.ALL;
            }
        } else {
            return Channel.ALL;
        }
    }
}
