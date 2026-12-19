package beng.kung.client.ui;

import static net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class KungHudElementRegistry {
    private static List<KungHudElement> registeredHudElements = new ArrayList<>();

    public static void init() {
        attachElementBefore(
                VanillaHudElements.PLAYER_LIST,
                Identifier.fromNamespaceAndPath("kung", "kung_hud_element"),
                (graphics, deltaTracker) -> {
                    for (KungHudElement khe : registeredHudElements) {
                        if (khe.isVisible()) {
                            khe.drawTranslated(graphics);
                        }
                    }
                });
    }

    public static List<KungHudElement> getRegisteredHudElements() {
        return registeredHudElements;
    }

    public static void register(KungHudElement kungHudElement) {
        registeredHudElements.add(kungHudElement);
    }
}
