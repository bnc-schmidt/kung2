package beng.kung.client.features.util.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.KungHudElement;
import beng.kung.client.ui.Theme;
import java.time.Duration;
import java.time.Instant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ChatChannelOverlay extends KungHudElement {

    public ChatChannelOverlay() {
        super(
                KungConfig.CHAT_CHANNEL_OVERLAY,
                KungConfig.CHAT_CHANNEL_OVERLAY_POS_X,
                KungConfig.CHAT_CHANNEL_OVERLAY_POS_Y);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        MutableComponent textComponent = getTextComponent();
        graphics.text(
                Minecraft.getInstance().font,
                textComponent,
                0,
                0, // (yTop + yBottom) / 2,
                Theme.COLOR_WHITE);
    }

    @Override
    public boolean isVisible() {
        return KungConfig.CHAT_CHANNEL_OVERLAY.isActivated()
                && KungConfig.CHAT_CHANNELS.isActivated()
                && Minecraft.getInstance().gui.screen() instanceof ChatScreen;
    }

    @Override
    public int getWidth() {
        return Minecraft.getInstance().font.width(getTextComponent());
    }

    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    private MutableComponent getTextComponent() {
        MutableComponent channelTextComponent = Component.literal("Chat: ").withColor(Theme.COLOR_GREEN);
        Channel currentChannel = ChatChannelReader.getCurrentChatChannel();
        if (currentChannel == null) {
            channelTextComponent.append(Component.literal("unknown").withColor(Theme.COLOR_GREY));
        } else {
            if (currentChannel == Channel.DM) {
                channelTextComponent.append(Component.literal(ChatChannelReader.getPlayerNameForDM())
                        .withColor(Theme.COLOR_DM));
                Instant conversationEnd = ChatChannelReader.getConversationEnd();
                if (conversationEnd != null) {
                    String timeLeft = "";
                    Duration timeLeftDuration = Duration.between(Instant.now(), conversationEnd);
                    if (conversationEnd.isAfter(Instant.now())) {
                        long minutes = timeLeftDuration.toMinutes();
                        if (minutes > 0) {
                            timeLeft += minutes + "m";
                        }
                        timeLeft += timeLeftDuration.toSecondsPart() + "s";
                        channelTextComponent.append(
                                Component.literal(" " + timeLeft).withColor(Theme.COLOR_GREY));
                    } else {
                        channelTextComponent.append(
                                Component.literal(" conversation ended").withColor(Theme.COLOR_RED));
                    }
                }
            } else {
                channelTextComponent.append(
                        Component.literal(currentChannel.channelName).withColor(currentChannel.color));
            }
        }
        return channelTextComponent;
    }
}
