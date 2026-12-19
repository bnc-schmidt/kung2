package beng.kung.client.features.chatChannels;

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
        if (!KungConfig.featChatChannels.isActivated() || !KungConfig.groupSettingChatTabButtons.isActivated()) {
            return true;
        }
        boolean allChatSelected = selectedChannel == Channel.ALL;
        boolean selectedChannelNotFiltered;
        Channel c = TextHelper.getChannel(guiMessage.content().getString());
        switch (c) {
            case PARTY -> selectedChannelNotFiltered = KungConfig.toggleSettingAllChatShowsParty.isActivated();
            case COOP -> selectedChannelNotFiltered = KungConfig.toggleSettingAllChatShowsCOOP.isActivated();
            case GUILD -> selectedChannelNotFiltered = KungConfig.toggleSettingAllChatShowsGuild.isActivated();
            case OFFICER -> selectedChannelNotFiltered = KungConfig.toggleSettingAllChatShowsOfficer.isActivated();
            case DM -> selectedChannelNotFiltered = KungConfig.toggleSettingAllChatShowsDM.isActivated();
            default -> selectedChannelNotFiltered = false;
        }
        boolean channelMatchesSelectedTab = c == selectedChannel;
        return (allChatSelected && selectedChannelNotFiltered) || channelMatchesSelectedTab;
    }

    public static Channel getSelectedChannel() {
        return selectedChannel;
    }
}
