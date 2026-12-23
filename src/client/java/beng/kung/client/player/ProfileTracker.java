package beng.kung.client.player;

import beng.kung.client.util.TextHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class ProfileTracker {
    private static String currentProfileID = "";

    public static void init() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (TextHelper.cleanMessage(message.getString()).startsWith("Profile ID: ")) {
                currentProfileID = TextHelper.cleanMessage(message.getString()).substring(12);
            } else if (TextHelper.cleanMessage(message.getString()).startsWith("Switching to profile")) {
                currentProfileID = "";
            }
        });
    }

    public static String getCurrentProfileID() {
        if (currentProfileID.isEmpty()) return null;
        return currentProfileID;
    }
}
