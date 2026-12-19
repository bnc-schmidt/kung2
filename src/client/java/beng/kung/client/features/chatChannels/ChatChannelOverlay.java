package beng.kung.client.features.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.Theme;
import java.awt.*;
import java.time.Duration;
import java.time.Instant;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public class ChatChannelOverlay {

    public static void init() {

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.PLAYER_LIST,
                Identifier.fromNamespaceAndPath("kung", "chat_channel_overlay"),
                (graphics, deltaTracker) -> {
                    if (KungConfig.featChatChannels.isActivated()
                            && Minecraft.getInstance().gui.screen() instanceof ChatScreen) {
                        MutableComponent channelTextComponent =
                                Component.literal("Chat: ").withColor(Theme.COLOR_GREEN);
                        Channel currentChannel = ChatChannelReader.getCurrentChatChannel();
                        if (currentChannel == null) {
                            channelTextComponent.append(
                                    Component.literal("unknown").withColor(Theme.COLOR_GREY));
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
                                        channelTextComponent.append(Component.literal(" " + timeLeft)
                                                .withColor(Theme.COLOR_GREY));
                                    } else {
                                        channelTextComponent.append(Component.literal(" conversation ended")
                                                .withColor(Theme.COLOR_RED));
                                    }
                                }
                            } else {
                                channelTextComponent.append(Component.literal(currentChannel.channelName)
                                        .withColor(currentChannel.color));
                            }
                        }
                        int yTop = (int) (KungConfig.numberSettingChatChannelOverlayPosY.getValue());
                        int yBottom = yTop + 26;
                        int x = (int) (KungConfig.numberSettingChatChannelOverlayPosX.getValue());
                        graphics.text(
                                Minecraft.getInstance().font,
                                channelTextComponent,
                                x,
                                (yTop + yBottom) / 2,
                                Theme.COLOR_WHITE);
                    }
                });
    }
}
