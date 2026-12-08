package beng.kung.client.player;

import beng.kung.client.KungClient;
import beng.kung.client.ServerSession;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import net.minecraft.nbt.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProfileData {
    public static final Logger LOGGER = LoggerFactory.getLogger(ProfileData.class);
    public static final Set<String> PROFILE_NAMES = Set.of(
            "apple",
            "banana",
            "blueberry",
            "coconut",
            "cucumber",
            "grapes",
            "kiwi",
            "lemon",
            "lime",
            "mango",
            "orange",
            "papaya",
            "peach",
            "pear",
            "pineapple",
            "pomegranate",
            "raspberry",
            "strawberry",
            "tomato",
            "watermelon",
            "zucchini");

    public static String getUUID(String player) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.minecraftservices.com/minecraft/profile/lookup/name/" + player))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> response = KungClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            switch (response.statusCode()) {
                case 200:
                    return JsonParser.parseString(response.body())
                            .getAsJsonObject()
                            .get("id")
                            .getAsString();
                default:
                    LOGGER.error(
                            "HttpResponse status code " + response.statusCode() + " when fetching UUID of " + player);
            }
        } catch (Exception e) {
            LOGGER.error("Exception when fetching UUID of " + player, e);
        }
        return null;
    }

    /**
     *
     * @param UUID
     * @param profileName {@code empty String} returns selected profile
     * @return
     */
    public static JsonObject getProfile(String UUID, String profileName) {
        String profiles = ServerSession.get("/hypixel/profiles?uuid=" + UUID);
        if (profiles == null) {
            return null;
        }
        JsonArray profileArray =
                JsonParser.parseString(profiles).getAsJsonObject().getAsJsonArray("profiles");
        for (JsonElement profile : profileArray) {
            JsonObject selectedProfile = profile.getAsJsonObject();
            if (profileName.equals("")) {
                if (selectedProfile.get("selected").getAsBoolean()) {
                    return selectedProfile
                            .get("members")
                            .getAsJsonObject()
                            .get(UUID)
                            .getAsJsonObject();
                }
            } else if (selectedProfile.get("cute_name").getAsString().equalsIgnoreCase(profileName)) {
                return selectedProfile
                        .get("members")
                        .getAsJsonObject()
                        .get(UUID)
                        .getAsJsonObject();
            }
        }
        return null;
    }

    public static JsonElement getValueFromProfile(JsonObject profileObject, String pathToValue) {
        String[] partsOfThePath = pathToValue.split("\\.");
        JsonElement current = profileObject;
        for (String part : partsOfThePath) {
            if (current == null || !current.isJsonObject()) {
                return null;
            }
            current = current.getAsJsonObject().get(part);
        }
        return current;
    }

    public static List<CompoundTag> getItemsFromProfile(JsonObject profileObject, String pathToItems) {
        JsonElement encodedItems = getValueFromProfile(profileObject, pathToItems);
        if (encodedItems == null) {
            return List.of();
        }
        byte[] bytes = Base64.getDecoder().decode(encodedItems.getAsString());
        try {
            CompoundTag root = NbtIo.readCompressed(new ByteArrayInputStream(bytes), NbtAccounter.unlimitedHeap());

            ListTag itemList = root.getListOrEmpty("i");
            if (itemList.isEmpty()) {
                return List.of();
            }
            ArrayList<CompoundTag> items = new ArrayList<>();

            for (int i = 0; i < itemList.size(); i++) {
                items.add(itemList.getCompoundOrEmpty(i));
            }
            return items;
        } catch (Exception e) {
            LOGGER.error("Exception when trying to fetch item data from profile", e);
        }
        return List.of();
    }

    public static double runsNeededForClassLevel(JsonObject profileObject, String className, int level, String floor) {
        if (floor == null) {
            floor = "m7";
        }
        JsonElement classXPElement;
        if (!className.equals("catacombs")) {
            classXPElement = getValueFromProfile(profileObject, "dungeons.player_classes." + className + ".experience");
        } else {
            classXPElement = getValueFromProfile(profileObject, "dungeons.dungeon_types." + className + ".experience");
        }
        double xpOwned = (classXPElement == null) ? 0 : classXPElement.getAsDouble();
        double xpLeft = Dungeons.getXPNeededForLevel(level) - xpOwned;
        if (xpLeft <= 0) {
            return 0;
        }
        double runsNeeded;

        double modifiers = 1.0d;

        // Hecatomb
        if (className.equals("catacombs")) {
            modifiers += 0.02;
        } else {
            modifiers += 0.04;
        }

        // Scarf bonus
        // Catacombs Expert Ring
        List<CompoundTag> accessories = getItemsFromProfile(profileObject, "inventory.bag_contents.talisman_bag.data");
        ArrayList<String> tags = new ArrayList<>();
        for (CompoundTag tag : accessories) {
            try {
                tags.add(tag.getCompoundOrEmpty("tag")
                        .getCompoundOrEmpty("ExtraAttributes")
                        .getStringOr("id", ""));
            } catch (Exception e) {
                LOGGER.error("Exception when trying to look for scarf's accessory", e);
            }
        }
        if (tags.contains("SCARF_GRIMOIRE")) {
            modifiers += 0.06;
        } else if (tags.contains("SCARF_THESIS")) {
            modifiers += 0.04;
        } else if (tags.contains("SCARF_STUDIES")) {
            modifiers += 0.02;
        }
        if (className.equals("catacombs") && tags.contains("CATACOMBS_EXPERT_RING")) {
            modifiers += 0.1;
        }

        // Essence perk
        JsonElement perkLevel = null;
        switch (className) {
            case "archer":
                perkLevel = getValueFromProfile(profileObject, "player_data.perks.toxophilite");
                break;
            case "berserk":
                perkLevel = getValueFromProfile(profileObject, "player_data.perks.unbridled_rage");
                break;
            case "healer":
                perkLevel = getValueFromProfile(profileObject, "player_data.perks.heart_of_gold");
                break;
            case "mage":
                perkLevel = getValueFromProfile(profileObject, "player_data.perks.cold_efficiency");
                break;
            case "tank":
                perkLevel = getValueFromProfile(profileObject, "player_data.perks.diamond_in_the_rough");
                break;
        }
        if (perkLevel != null) {
            modifiers += perkLevel.getAsInt() * 0.02;
        }

        // Graduate Shard
        JsonElement graduateShard = getValueFromProfile(profileObject, "attributes.stacks.catacombs_graduate");
        if (graduateShard != null && !className.equals("catacombs")) {
            modifiers += Attributes.getLevelFromShardCount(graduateShard.getAsInt(), 3) * 0.02;
        }

        // Explorer Shard
        JsonElement explorerShard = getValueFromProfile(profileObject, "attributes.stacks.catacombs_explorer");
        if (explorerShard != null && className.equals("catacombs")) {
            modifiers += Attributes.getLevelFromShardCount(explorerShard.getAsInt(), 3) * 0.01;
        }

        // Completion bonus
        JsonElement completions = null;
        if (className.equals("catacombs")) {
            if (floor.startsWith("f")) {
                completions = getValueFromProfile(
                        profileObject, "dungeons.dungeon_types.catacombs.tier_completions." + floor.charAt(1));
            } else if (floor.startsWith("m")) {
                completions = getValueFromProfile(
                        profileObject, "dungeons.dungeon_types.master_catacombs.tier_completions." + floor.charAt(1));
            }
            if (completions != null) {
                if (floor.equals("f6")) {
                    modifiers += Math.clamp((completions.getAsInt() - 1) * 0.02, 0, 1.0);
                } else if (floor.equals("f7") || floor.startsWith("m")) {
                    modifiers += Math.clamp((completions.getAsInt() - 1) * 0.02, 0, 0.5);
                } else {
                    modifiers += Math.clamp((completions.getAsInt() - 1) * 0.02, 0, 1.5);
                }
            }
        }

        switch (floor) {
            case "f0":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[0] * modifiers);
                break;
            case "f1":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[1] * modifiers);
                break;
            case "f2":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[2] * modifiers);
                break;
            case "f3":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[3] * modifiers);
                break;
            case "f4":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[4] * modifiers);
                break;
            case "f5":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[5] * modifiers);
                break;
            case "f6":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[6] * modifiers);
                break;
            case "f7":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[7] * modifiers);
                break;
            case "m1":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[8] * modifiers);
                break;
            case "m2":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[9] * modifiers);
                break;
            case "m3":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[10] * modifiers);
                break;
            case "m4":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[11] * modifiers);
                break;
            case "m5":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[12] * modifiers);
                break;
            case "m6":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[13] * modifiers);
                break;
            case "m7":
                runsNeeded = xpLeft / (Dungeons.BASE_EXP_PER_RUN[14] * modifiers);
                break;
            default:
                runsNeeded = -1;
                break;
        }
        return runsNeeded;
    }
}
