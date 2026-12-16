package beng.kung.client.features.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.util.TextHelper;
import net.minecraft.client.Minecraft;

public class ChatChannelTabs {
    private static Channel selectedChannel = Channel.ALL;

    public static void init() {
        // Create
    }

    public static void switchChannel(Channel channel) {
        selectedChannel = channel;
        Minecraft.getInstance()
                .gui
                .hud
                .getChat()
                .setVisibleMessageFilter(guiMessage -> selectedChannel == Channel.ALL
                        || TextHelper.getChannel(guiMessage.content().getString()) == selectedChannel);
    }

    public static Channel getSelectedChannel() {
        return selectedChannel;
    }
}
