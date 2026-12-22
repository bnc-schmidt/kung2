package beng.kung.client.player;

import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Sacks {
    public static final Logger LOGGER = LoggerFactory.getLogger(Sacks.class);

    public record SackItem(String name, String id, int amount) {}

    public static HashMap<String, SackItem> sackItems = new HashMap<>();

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> container) {
                if (container.getTitle().getString().contains("Sack")
                        && !container.getTitle().getString().equals("Sack of Sacks")) {
                    ScreenEvents.afterTick(container).register(screen1 -> {
                        for (Slot slot : container.getMenu().slots) {
                            ItemLore lore = slot.getItem().get(DataComponents.LORE);
                            if (lore == null) {
                                continue;
                            }
                            List<Component> lines = lore.lines();
                            for (Component line : lines) {
                                if (line.getString().startsWith("Stored: ")) {
                                    CustomData customData = slot.getItem().get(DataComponents.CUSTOM_DATA);
                                    sackItems.put(
                                            slot.getItem().getHoverName().getString(),
                                            new SackItem(
                                                    slot.getItem()
                                                            .getHoverName()
                                                            .getString(),
                                                    customData != null
                                                            ? customData
                                                                    .copyTag()
                                                                    .getStringOr("id", "")
                                                            : "",
                                                    Integer.parseInt(line.getString()
                                                            .replace("Stored: ", "")
                                                            .split("/")[0]
                                                            .replace(",", ""))));
                                }
                            }
                        }
                    });
                }
            }
        });
    }
}
