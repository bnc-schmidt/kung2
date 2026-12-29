package beng.kung.client.features.util.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.util.TextHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.GuiMessage;

public class ChatChannelTabs {
    private static Channel selectedChannel = Channel.ALL;

    public static void init() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            switchChannel(selectedChannel);
        });
    }

    public static void switchChannel(Channel channel) {
        selectedChannel = channel;
        Minecraft.getInstance().gui.hud.getChat().rescaleChat();
    }

    public static boolean isMessageShown(GuiMessage guiMessage) {
        if (!KungConfig.CHAT_CHANNELS.isActivated() || !KungConfig.CHAT_TAB_BUTTONS.isActivated()) {
            return true;
        }
        boolean allChatSelected = selectedChannel == Channel.ALL;
        boolean selectedChannelNotFiltered;
        Channel c = TextHelper.getChannel(guiMessage.content().getString());
        switch (c) {
            case PARTY -> selectedChannelNotFiltered = KungConfig.ALL_CHAT_SHOWS_PARTY.isActivated();
            case COOP -> selectedChannelNotFiltered = KungConfig.ALL_CHAT_SHOWS_COOP.isActivated();
            case GUILD -> selectedChannelNotFiltered = KungConfig.ALL_CHAT_SHOWS_GUILD.isActivated();
            case OFFICER -> selectedChannelNotFiltered = KungConfig.ALL_CHAT_SHOWS_OFFICER.isActivated();
            case DM -> selectedChannelNotFiltered = KungConfig.ALL_CHAT_SHOWS_DM.isActivated();
            default -> selectedChannelNotFiltered = false;
        }
        boolean channelMatchesSelectedTab = c == selectedChannel;
        return (allChatSelected && selectedChannelNotFiltered) || channelMatchesSelectedTab;
    }

    public static Channel getSelectedChannel() {
        return selectedChannel;
    }
}
