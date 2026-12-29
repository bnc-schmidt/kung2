package beng.kung.client.ui;

import static net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore;

import beng.kung.client.features.util.chatChannels.ChatChannelOverlay;
import beng.kung.client.features.util.performanceOverlay.PerformanceHud;
import beng.kung.client.features.util.ragTimer.RagTimerHud;
import beng.kung.client.features.util.sackTracker.SackTrackerHud;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;

public class KungHudElementRegistry {
    private static List<KungHudElement> registeredHudElements = new ArrayList<>();

    public static void init() {
        attachElementBefore(
                VanillaHudElements.PLAYER_LIST,
                Identifier.fromNamespaceAndPath("kung", "kung_hud_element"),
                (graphics, deltaTracker) -> {
                    for (KungHudElement khe : registeredHudElements) {
                        if (khe.showInInventory()
                                && Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen) {
                            continue;
                        }
                        if (khe.isVisible()) {
                            khe.drawTranslated(graphics, -10000, -10000);
                        }
                    }
                });
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen) {
                ScreenMouseEvents.allowMouseClick(screen).register((screen1, event) -> {
                    boolean canMinecraftHaveTheClick = true;
                    for (KungHudElement khe : registeredHudElements) {
                        if (khe.showInInventory() && khe.isVisible()) {
                            if (khe.mouseClicked(event)) {
                                canMinecraftHaveTheClick = false;
                            }
                        }
                    }
                    return canMinecraftHaveTheClick;
                });
                ScreenKeyboardEvents.allowKeyPress(screen).register((screen1, event) -> {
                    boolean canMinecraftHaveTheKeyPress = true;
                    for (KungHudElement khe : registeredHudElements) {
                        if (khe.showInInventory() && khe.isVisible()) {
                            if (khe.keyPressed(event)) {
                                canMinecraftHaveTheKeyPress = false;
                            }
                        }
                    }
                    return canMinecraftHaveTheKeyPress;
                });
                ScreenEvents.afterBackground(screen).register((screen1, graphics, mouseX, mouseY, tickProgress) -> {
                    for (KungHudElement khe : registeredHudElements) {
                        if (khe.showInInventory() && khe.isVisible()) {
                            khe.drawTranslated(graphics, mouseX, mouseY);
                        }
                    }
                });
            }
        });

        register(new ChatChannelOverlay());
        register(new PerformanceHud());
        register(new SackTrackerHud());
        register(new RagTimerHud());
    }

    public static List<KungHudElement> getRegisteredHudElements() {
        return registeredHudElements;
    }

    public static void register(KungHudElement kungHudElement) {
        registeredHudElements.add(kungHudElement);
    }
}
