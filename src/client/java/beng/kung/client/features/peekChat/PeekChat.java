package beng.kung.client.features.peekChat;

import beng.kung.Kung;
import beng.kung.client.config.KungConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PeekChat {
    public static final Logger LOGGER = LoggerFactory.getLogger(PeekChat.class);
    public static final String KEYBIND_NAME = "key.kung.peek_chat";
    public static KeyMapping.Category CATEGORY;
    public static KeyMapping peekKey;
    private static boolean peeking = false;
    private static boolean wasPeeking = false;

    public static void init() {
        CATEGORY = KeyMapping.Category.register(Kung.id("kung_keybinds"));

        peekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEYBIND_NAME, // The translation key for the key mapping.
                InputConstants.Type.KEYBOARD, // The type of the keybinding.
                InputConstants.KEY_Z, // The keycode of the key.
                PeekChat.CATEGORY // The category of the mapping.
                ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (PeekChat.peekKey.isDown() && !wasPeeking) {
                peeking = true;
                LOGGER.info("peeking");
            } else if (!PeekChat.peekKey.isDown() && wasPeeking) {
                peeking = false;
                LOGGER.info("no peeking");
                resetScrollHeight();
            }
            wasPeeking = PeekChat.peekKey.isDown();
        });

        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof InventoryScreen) && !(screen instanceof ContainerScreen)) {
                return;
            }

            ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
                if (!PeekChat.peekKey.matches(keyEvent)) return;

                PeekChat.handleKeyPressInScreen(client);
            });
        });
    }

    public static boolean isPeeking() {
        return peeking && KungConfig.featPeekChat.isActivated();
    }

    private static void afterKeyRelease(Screen screen) {}

    private static void handleKeyPressInScreen(Minecraft client) {}

    public static void scroll(double mouseWheelScrolledDistance) {
        Minecraft.getInstance().gui.hud.getChat().scrollChat((int)
                (KungConfig.numberSettingScrollDistance.getValue() * mouseWheelScrolledDistance));
    }

    public static void resetScrollHeight() {
        Minecraft.getInstance().gui.hud.getChat().resetChatScroll();
    }
}
