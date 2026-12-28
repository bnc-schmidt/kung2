package beng.kung.client.player;

import beng.kung.client.InstanceTracker;
import beng.kung.client.KungClient;
import beng.kung.client.ServerSession;
import beng.kung.client.config.KungConfig;
import beng.kung.client.features.sackTracker.SackTracker;
import beng.kung.client.features.sackTracker.SackTrackerEntry;
import beng.kung.client.ui.Theme;
import beng.kung.client.util.JsonHelper;
import beng.kung.client.util.TextHelper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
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
                                if (line.getString().trim().startsWith("Amount: ")
                                        || line.getString().startsWith("Stored: ")) {
                                    CustomData customData = slot.getItem().get(DataComponents.CUSTOM_DATA);
                                    Component name = slot.getItem().getHoverName();
                                    String id = customData != null
                                            ? customData.copyTag().getStringOr("id", "")
                                            : "";
                                    String amountString = line.getString()
                                            .trim()
                                            .replace("Amount: ", "")
                                            .replace("Stored: ", "")
                                            .split("/")[0]
                                            .replace(",", "");
                                    int amount = Integer.parseInt(amountString);
                                    if (getSackMap().containsKey(name.getString())) {
                                        changeItemAmount(name.getString(), amount);
                                    } else {
                                        getSackMap().put(name.getString(), new SackItem(name, id, amount));
                                    }
                                    break;
                                }
                            }
                        }
                    });
                }
            }
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (TextHelper.cleanMessage(message.getString()).startsWith("[Sacks]")) {
                HashMap<String, Integer> changedAmounts = new HashMap<>();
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
                                if (changedAmounts.containsKey(item)) {
                                    changedAmounts.put(item, changedAmounts.get(item) + amount);
                                } else {
                                    changedAmounts.put(
                                            item, getSackMap().get(item).amount() + amount);
                                }
                            }
                        }
                    }
                }
                changedAmounts.forEach(Sacks::changeItemAmount);
                SackTracker.saveTrackedItems();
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
            String profileID = profileObject.get("profile_id").getAsString();
            HashMap<String, SackItem> sackItems = getSackMapFromProfile(profileID);
            Minecraft.getInstance().execute(() -> {
                sackItems.forEach((itemHoverName, sackItem) -> {
                    if (itemHoverName.matches(".+ Gemstones")) {
                        int amount = 0;
                        String itemID = itemHoverName
                                .substring(0, itemHoverName.indexOf(" "))
                                .toUpperCase();
                        JsonElement rough = lastApiResponse.get("ROUGH_" + itemID + "_GEM");
                        JsonElement flawd = lastApiResponse.get("FLAWED_" + itemID + "_GEM");
                        JsonElement finee = lastApiResponse.get("FINE_" + itemID + "_GEM");
                        if (rough != null) amount += rough.getAsInt();
                        if (flawd != null) amount += flawd.getAsInt() * 80;
                        if (finee != null) amount += finee.getAsInt() * 6400;
                        changeItemAmount(itemHoverName, amount, profileID);
                    } else if (lastApiResponse.get(sackItem.id) != null) {
                        changeItemAmount(
                                itemHoverName, lastApiResponse.get(sackItem.id).getAsInt(), profileID);
                    }
                });
                SackTracker.saveTrackedItems();
            });
        });
    }

    public static void changeItemAmount(String itemName, int newAmount) {
        changeItemAmount(itemName, newAmount, ProfileTracker.getCurrentProfileID());
    }

    public static void changeItemAmount(String itemName, int newAmount, String profileID) {
        SackItem oldItem = getSackMapFromProfile(profileID).get(itemName);
        getSackMapFromProfile(profileID).put(itemName, new SackItem(oldItem.name, oldItem.id, newAmount));
        List<SackTrackerEntry> trackedItems = SackTracker.getTrackedItems();
        for (SackTrackerEntry entry : trackedItems) {
            if (entry.itemName.equals(itemName)) {
                if (newAmount >= entry.goalAmount && (oldItem.amount < entry.goalAmount)) {
                    if (KungConfig.SACK_TRACKER_TITLE.isActivated()) {
                        MutableComponent title = Component.empty();
                        title.append(oldItem.name);
                        title.append(" done!").withColor(Theme.COLOR_GREEN).withStyle(ChatFormatting.BOLD);
                        Minecraft.getInstance().gui.hud.setTimes(10, 30, 20);
                        Minecraft.getInstance().gui.hud.setTitle(title);
                    }
                    if (KungConfig.SACK_TRACKER_SOUND.isActivated()) {
                        SoundManager sounds = Minecraft.getInstance().getSoundManager();
                        float g = 1.059f;
                        float c = 1.414f;
                        float e = 1.782f;
                        sounds.playDelayed(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), g, 1.0f), 0);
                        sounds.playDelayed(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), c, 1.0f), 3);
                        sounds.playDelayed(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), e, 1.0f), 5);
                    }
                }
            }
        }
    }
}
