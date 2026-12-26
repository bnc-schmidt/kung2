package beng.kung.client.player;

import beng.kung.client.InstanceTracker;
import beng.kung.client.KungClient;
import beng.kung.client.ServerSession;
import beng.kung.client.features.sackTracker.SackTracker;
import beng.kung.client.util.JsonHelper;
import beng.kung.client.util.TextHelper;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Sacks {
    public static final Logger LOGGER = LoggerFactory.getLogger(Sacks.class);

    public record SackItem(Component name, String id, int amount) {}

    public static HashMap<String, HashMap<String, SackItem>> sackItemsPerProfile = new HashMap<>();

    private static JsonObject lastApiResponse = null;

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
                                if (line.getString().trim().startsWith("Amount: ")) {
                                    CustomData customData = slot.getItem().get(DataComponents.CUSTOM_DATA);
                                    getSackMap()
                                            .put(
                                                    slot.getItem()
                                                            .getHoverName()
                                                            .getString(),
                                                    new SackItem(
                                                            slot.getItem().getHoverName(),
                                                            customData != null
                                                                    ? customData
                                                                            .copyTag()
                                                                            .getStringOr("id", "")
                                                                    : "",
                                                            Integer.parseInt(line.getString()
                                                                    .trim()
                                                                    .replace("Amount: ", "")
                                                                    .split("/")[0]
                                                                    .replace(",", ""))));
                                    LOGGER.info("test");
                                    break;
                                } else if (line.getString().startsWith("Stored: ")) {
                                    CustomData customData = slot.getItem().get(DataComponents.CUSTOM_DATA);
                                    getSackMap()
                                            .put(
                                                    slot.getItem()
                                                            .getHoverName()
                                                            .getString(),
                                                    new SackItem(
                                                            slot.getItem().getHoverName(),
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

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (TextHelper.cleanMessage(message.getString()).startsWith("[Sacks]")) {
                List<Component> messageContents = message.toFlatList();
                boolean added = false;
                boolean removed = false;
                for (Component component : messageContents) {
                    if (component.getStyle().getHoverEvent() == null) {
                        continue;
                    }
                    HoverEvent hoverText = component.getStyle().getHoverEvent();
                    if (hoverText instanceof HoverEvent.ShowText(Component value)) {
                        String[] itemLines = value.getString().split("\n");
                        for (String itemLine : itemLines) {
                            itemLine = itemLine.replaceFirst(" \\(.+ Sack\\)", "")
                                    .strip()
                                    .replace(",", "");
                            if (itemLine.equals("Added items:")) {
                                if (added) break;
                                added = true;
                            } else if (itemLine.equals("Removed items:")) {
                                if (removed) break;
                                removed = true;
                            }
                            if (!itemLine.startsWith("+") && !itemLine.startsWith("-")) {
                                continue;
                            }
                            String[] amountAndItem = itemLine.split(" ", 2);
                            int amount = Integer.parseInt(amountAndItem[0]);
                            String item = amountAndItem[1];
                            if (item.matches(".*(Rough|Flawed|Fine).*Gemstone")) {
                                amount *= (item.contains("Rough") ? 1 : (item.contains("Flawed") ? 80 : 6400));
                                item = item.substring(item.indexOf(" ", 4) + 1) + "s";
                            }
                            if (getSackMap().containsKey(item)) {
                                getSackMap()
                                        .put(
                                                item,
                                                new SackItem(
                                                        getSackMap().get(item).name(),
                                                        getSackMap().get(item).id(),
                                                        getSackMap().get(item).amount() + amount));
                                SackTracker.saveTrackedItems();
                            }
                        }
                    }
                }
            }
        });
        InstanceTracker.register(Sacks::fetchSackApiData);
    }

    public static HashMap<String, SackItem> getSackMapFromProfile(String profileID) {
        if (!sackItemsPerProfile.containsKey(profileID)) {
            sackItemsPerProfile.put(profileID, new HashMap<>());
        }
        return sackItemsPerProfile.get(profileID);
    }

    public static HashMap<String, SackItem> getSackMap() {
        return getSackMapFromProfile(ProfileTracker.getCurrentProfileID());
    }

    public static void fetchSackApiData() {
        KungClient.EXECUTOR.execute(() -> {
            String sackData = ServerSession.get(
                    "/hypixel/sacks?uuid=" + Minecraft.getInstance().getUser().getProfileId());
            JsonObject profileObject = JsonParser.parseString(sackData)
                    .getAsJsonObject()
                    .get("profiles")
                    .getAsJsonArray()
                    .get(0)
                    .getAsJsonObject();
            String path = "members."
                    + Minecraft.getInstance()
                            .getUser()
                            .getProfileId()
                            .toString()
                            .replace("-", "") + ".inventory.sacks_counts";
            lastApiResponse =
                    JsonHelper.getValueFromJsonObject(profileObject, path).getAsJsonObject();

            // Use data to fix wrong sack tracker information
            HashMap<String, SackItem> sackItems =
                    getSackMapFromProfile(profileObject.get("profile_id").getAsString());
            Minecraft.getInstance().execute(() -> {
                sackItems.forEach((itemHoverName, sackItem) -> {
                    if (itemHoverName.matches(".+ Gemstones")) {
                        int amount = 0;
                        String itemID = itemHoverName
                                .substring(0, itemHoverName.indexOf(" "))
                                .toUpperCase();
                        amount += lastApiResponse
                                        .get("ROUGH_" + itemID + "_GEM")
                                        .getAsInt()
                                + lastApiResponse
                                                .get("FLAWED_" + itemID + "_GEM")
                                                .getAsInt()
                                        * 80
                                + lastApiResponse.get("FINE_" + itemID + "_GEM").getAsInt() * 6400;
                        sackItems.put(itemHoverName, new SackItem(sackItem.name, sackItem.id, amount));
                    } else if (lastApiResponse.get(sackItem.id) != null) {
                        sackItems.put(
                                itemHoverName,
                                new SackItem(
                                        sackItem.name,
                                        sackItem.id,
                                        lastApiResponse.get(sackItem.id).getAsInt()));
                    }
                });
                SackTracker.saveTrackedItems();
            });
        });
    }
}
