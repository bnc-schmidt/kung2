package beng.kung.client.features.sackTracker;

import beng.kung.client.KungClient;
import beng.kung.client.mixins.AbstractContainerScreenMixin;
import beng.kung.client.player.ProfileTracker;
import beng.kung.client.player.Sacks;
import beng.kung.client.ui.Theme;
import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SackTracker {
    public static final Logger LOGGER = LoggerFactory.getLogger(SackTracker.class);
    public static final String SACK_TRACKER_FILE = "sack_tracker_data.json";

    private static LinkedHashMap<String, LinkedHashMap<String, Integer>> listPerProfile = new LinkedHashMap<>();
    public static final String SACK_TRACKER_KEYBIND = "key.kung.sack_tracker_toggle_tracking";
    public static KeyMapping trackKey;

    public static void init() {
        trackKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                SACK_TRACKER_KEYBIND, InputConstants.Type.KEYBOARD, InputConstants.KEY_T, KungClient.CATEGORY));
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> sackScreen) {
                ScreenKeyboardEvents.beforeKeyPress(sackScreen).register((screen1, keyEvent) -> {
                    if (trackKey.matches(keyEvent)) {
                        Slot slot = ((AbstractContainerScreenMixin) sackScreen).getHoveredSlot();
                        if (slot == null) {
                            return;
                        }
                        if (Sacks.getSackMap()
                                .containsKey(slot.getItem().getHoverName().getString())) {
                            toggleTracking(slot.getItem());
                        }
                    }
                });
            }
        });
        loadTrackedItems();
    }

    public static void toggleTracking(ItemStack item) {
        LinkedHashMap<String, Integer> list = getTrackedItems();

        if (list.containsKey(item.getHoverName().getString())) {
            list.remove(item.getHoverName().getString());
        } else {
            list.put(item.getHoverName().getString(), -1);
        }
        saveTrackedItems();
    }

    public static LinkedHashMap<String, Integer> getTrackedItems() {
        if (ProfileTracker.getCurrentProfileID() == null) {
            return new LinkedHashMap<>();
        }
        LinkedHashMap<String, Integer> list = listPerProfile.get(ProfileTracker.getCurrentProfileID());
        if (list == null) {
            listPerProfile.put(ProfileTracker.getCurrentProfileID(), new LinkedHashMap<>());
            list = listPerProfile.get(ProfileTracker.getCurrentProfileID());
        }
        return list;
    }

    public static void saveTrackedItems() {
        try {
            JsonObject root = new JsonObject();
            listPerProfile.forEach((profileID, trackerList) -> {
                JsonObject trackData = new JsonObject();
                trackerList.forEach((item, goal) -> {
                    JsonObject value = new JsonObject();
                    value.addProperty("goal", goal);
                    Sacks.SackItem sackItem =
                            Sacks.getSackMapFromProfile(profileID).get(item);
                    if (sackItem != null) {
                        value.addProperty("stock", sackItem.amount());
                        value.addProperty("id", sackItem.id());
                        int color = Theme.COLOR_WHITE;
                        for (Component comp : sackItem.name().toFlatList()) {
                            if (comp.getStyle().getColor() != null) {
                                color = comp.getStyle().getColor().getValue();
                            }
                        }
                        value.addProperty("color", color);
                    } else {
                        value.addProperty("stock", -1);
                        value.addProperty("id", "?");
                        value.addProperty("color", Theme.COLOR_WHITE);
                    }
                    trackData.add(item, value);
                });
                root.add(profileID, trackData);
            });

            Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
            Path path = FabricLoader.getInstance().getConfigDir().resolve("kung");
            Files.createDirectories(path);
            Files.writeString(path.resolve(SACK_TRACKER_FILE), gson.toJson(root));
        } catch (Exception e) {
            LOGGER.error("Exception when trying to save Sack Tracker data", e);
        }
    }

    public static void loadTrackedItems() {
        try {
            Path path = FabricLoader.getInstance().getConfigDir().resolve("kung");
            Files.createDirectories(path);
            String contents = Files.readString(path.resolve(SACK_TRACKER_FILE));

            JsonObject root = JsonParser.parseString(contents).getAsJsonObject();
            for (String profile : root.keySet()) {
                JsonObject trackedItems = root.get(profile).getAsJsonObject();
                LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
                for (String item : trackedItems.keySet()) {
                    JsonObject goalAndAmount = trackedItems.get(item).getAsJsonObject();
                    map.put(item, goalAndAmount.get("goal").getAsInt());
                    Sacks.SackItem sackItem = new Sacks.SackItem(
                            Component.literal(item)
                                    .withColor(goalAndAmount.get("color").getAsInt()),
                            goalAndAmount.get("id").getAsString(),
                            goalAndAmount.get("stock").getAsInt());
                    if (sackItem.amount() > -1) {
                        Sacks.getSackMapFromProfile(profile).put(item, sackItem);
                    }
                }
                listPerProfile.put(profile, map);
            }
        } catch (Exception e) {
            LOGGER.error("Exception when trying to load Sack Tracker data", e);
        }
    }
}
