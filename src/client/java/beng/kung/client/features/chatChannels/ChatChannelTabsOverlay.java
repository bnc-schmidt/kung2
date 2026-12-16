package beng.kung.client.features.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.ui.Theme;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class ChatChannelTabsOverlay {

    private static class ChannelTabButton extends ImageButton {

        public ChannelTabButton(int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress) {
            super(x, y, width, height, sprites, onPress);
        }

        @Override
        public boolean shouldTakeFocusAfterInteraction() {
            return false;
        }

        @Override
        public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
            return null;
        }
    }

    private static Identifier TAB_BUTTON_PARTY,
            TAB_BUTTON_GUILD,
            TAB_BUTTON_DM,
            TAB_BUTTON_ALL,
            TAB_BUTTON_COOP,
            TAB_BUTTON_OFFICER;

    public static void init() {
        TAB_BUTTON_ALL = Identifier.fromNamespaceAndPath("kung", "tab_all");
        TAB_BUTTON_GUILD = Identifier.fromNamespaceAndPath("kung", "tab_guild");
        TAB_BUTTON_PARTY = Identifier.fromNamespaceAndPath("kung", "tab_party");
        TAB_BUTTON_COOP = Identifier.fromNamespaceAndPath("kung", "tab_coop");
        TAB_BUTTON_OFFICER = Identifier.fromNamespaceAndPath("kung", "tab_officer");
        TAB_BUTTON_DM = Identifier.fromNamespaceAndPath("kung", "tab_dm");

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (KungConfig.featChatChannels.isActivated()
                    && KungConfig.toggleSettingChatTabButtons.isActivated()
                    && screen instanceof ChatScreen) {
                int width = 20;
                int startX = Theme.TEXT_PADDING;
                int y = scaledHeight
                        - 40
                        - (int) (Minecraft.getInstance().gui.hud.getChat().getLinesPerPage()
                                * (int) (9
                                        * (Minecraft.getInstance()
                                                        .options
                                                        .chatLineSpacing()
                                                        .get()
                                                + 1))
                                * Minecraft.getInstance().options.chatScale().get())
                        - width
                        - 1;
                ChannelTabButton tabButtonAll =
                        new ChannelTabButton(startX, y, width, width, new WidgetSprites(TAB_BUTTON_ALL), button -> {
                            ChatChannelTabs.switchChannel(Channel.ALL);
                            screen.setFocused(true);
                        });
                ChannelTabButton tabButtonParty = new ChannelTabButton(
                        startX + 1 * (width + 2), y, width, width, new WidgetSprites(TAB_BUTTON_PARTY), button -> {
                            ChatChannelTabs.switchChannel(Channel.PARTY);
                            screen.setFocused(true);
                        });
                ChannelTabButton tabButtonGuild = new ChannelTabButton(
                        startX + 2 * (width + 2), y, width, width, new WidgetSprites(TAB_BUTTON_GUILD), button -> {
                            ChatChannelTabs.switchChannel(Channel.GUILD);
                            screen.setFocused(true);
                        });
                ChannelTabButton tabButtonDM = new ChannelTabButton(
                        startX + 3 * (width + 2), y, width, width, new WidgetSprites(TAB_BUTTON_DM), button -> {
                            ChatChannelTabs.switchChannel(Channel.DM);
                            screen.setFocused(true);
                        });
                ChannelTabButton tabButtonCOOP = new ChannelTabButton(
                        startX + 4 * (width + 2), y, width, width, new WidgetSprites(TAB_BUTTON_COOP), button -> {
                            ChatChannelTabs.switchChannel(Channel.COOP);
                            screen.setFocused(true);
                        });
                ChannelTabButton tabButtonOfficer = new ChannelTabButton(
                        startX + 5 * (width + 2), y, width, width, new WidgetSprites(TAB_BUTTON_OFFICER), button -> {
                            ChatChannelTabs.switchChannel(Channel.OFFICER);
                            screen.setFocused(true);
                        });
                Screens.getWidgets(screen)
                        .addAll(List.of(
                                tabButtonAll,
                                tabButtonParty,
                                tabButtonGuild,
                                tabButtonDM,
                                tabButtonCOOP,
                                tabButtonOfficer));
            }
        });
    }
}
