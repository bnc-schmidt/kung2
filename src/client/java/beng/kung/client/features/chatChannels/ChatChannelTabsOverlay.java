package beng.kung.client.features.chatChannels;

import beng.kung.client.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.config.Setting;
import beng.kung.client.config.ToggleSetting;
import beng.kung.client.ui.KungText;
import beng.kung.client.ui.Theme;
import beng.kung.client.util.ChatPatchesFixer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class ChatChannelTabsOverlay {

    private static class ChannelTabButton extends ImageButton {

        public ChannelTabButton(int x, int y, int width, int height, WidgetSprites sprites, OnPress onPress) {
            super(x, ChatPatchesFixer.getChatHeightFixed(y), width, height, sprites, onPress);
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

    private static class FilterButton extends AbstractWidget {
        public final ToggleSetting toggleSetting;

        public FilterButton(int x, int y, int width, int height, ToggleSetting toggleSetting) {
            super(x, ChatPatchesFixer.getChatHeightFixed(y), width, height, Component.empty());
            this.toggleSetting = toggleSetting;
        }

        @Override
        public boolean shouldTakeFocusAfterInteraction() {
            return false;
        }

        @Override
        public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
            return null;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            int size = 6;
            int sizeDifference = 2;
            int buttonX = (getX() + height / 2) - size / 2;
            int buttonY = (getY() + height / 2) - size / 2;
            if (isHovered) {
                graphics.fill(
                        getX(), getY(), getX() + width, getY() + height, Theme.COLOR_DARK_GREY_TRANSPARENT_HOVERED);
            } else {
                graphics.fill(getX(), getY(), getX() + width, getY() + height, Theme.COLOR_DARK_GREY_TRANSPARENT);
            }
            graphics.fill(buttonX, buttonY, buttonX + size, buttonY + size, Theme.COLOR_WHITE);
            if (toggleSetting.isActivated()) {
                graphics.fill(
                        buttonX + (sizeDifference / 2),
                        buttonY + (sizeDifference / 2),
                        buttonX + size - (sizeDifference / 2),
                        buttonY + size - (sizeDifference / 2),
                        Theme.COLOR_BLUE_KUNG);
            }
            KungText.text(
                    graphics,
                    Minecraft.getInstance().font,
                    toggleSetting.getName(),
                    getX() + 12,
                    getY() + height / 2 + 1,
                    Theme.COLOR_WHITE);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            super.onClick(event, doubleClick);
            toggleSetting.toggle();
            KungConfig.save();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {}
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
                    && KungConfig.groupSettingChatTabButtons.isActivated()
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
                List<FilterButton> filterButtons = new ArrayList<>();
                int filterButtonW = 0;
                for (Setting s : KungConfig.groupSettingChatTabButtons.getChildren()) {
                    if (s instanceof ToggleSetting ts) {
                        if (filterButtonW < Minecraft.getInstance().font.width(ts.getName())) {
                            filterButtonW = Minecraft.getInstance().font.width(ts.getName());
                        }
                    }
                }
                filterButtonW += 6 + Theme.TEXT_PADDING;
                int filterButtonH = 12;
                int filterButtonX = startX;
                int filterButtonY = y - filterButtonH;
                int counter = 0;
                for (Setting s : KungConfig.groupSettingChatTabButtons.getChildren()) {
                    if (s instanceof ToggleSetting ts) {
                        filterButtons.add(new FilterButton(
                                filterButtonX,
                                filterButtonY - counter * filterButtonH,
                                filterButtonW,
                                filterButtonH,
                                ts));
                        counter++;
                    }
                }
                Screens.getWidgets(screen).addAll(filterButtons);
                for (FilterButton fb : filterButtons) {
                    fb.visible = false;
                }
                ScreenEvents.beforeExtract(screen).register((screen1, graphics, mouseX, mouseY, tickProgress) -> {
                    boolean isHovered = tabButtonAll.isMouseOver(mouseX, mouseY);
                    for (FilterButton fb : filterButtons) {
                        if (!isHovered) {
                            isHovered = fb.isMouseOver(mouseX, mouseY);
                        }
                    }
                    for (FilterButton fb : filterButtons) {
                        fb.visible = isHovered;
                    }
                });
            }
        });
    }
}
