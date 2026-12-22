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
    public static JsonObject bestiaryData;

    public static String getUUID(String player) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.minecraftservices.com/minecraft/profile/lookup/name/" + player))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> response = KungClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return JsonParser.parseString(response.body())
                        .getAsJsonObject()
                        .get("id")
                        .getAsString();
            } else {
                LOGGER.error("HttpResponse status code " + response.statusCode() + " when fetching UUID of " + player);
            }
        } catch (Exception e) {
            LOGGER.error("Exception when fetching UUID of " + player, e);
        }
        return null;
    }

    /**
     *
     * @param profileName {@code empty String} returns selected profile
     */
    public static JsonObject getProfile(String UUID, String profileName) {
        String profiles = ServerSession.get("/hypixel/profiles?uuid=" + UUID);
        if (profiles == null) {
            return null;
        }
        JsonArray profileArray = null;
        JsonElement jse = JsonParser.parseString(profiles).getAsJsonObject().get("profiles");
        if (jse instanceof JsonArray) {
            profileArray = jse.getAsJsonArray();
        } else {
            return null;
        }
        for (JsonElement profile : profileArray) {
            JsonObject selectedProfile = profile.getAsJsonObject();
            if (profileName.isEmpty()) {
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

            ListTag itemList = root.getListOrEmpty("targetIndex");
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
        JsonElement perkLevel =
                switch (className) {
                    case "archer" -> getValueFromProfile(profileObject, "player_data.perks.toxophilite");
                    case "berserk" -> getValueFromProfile(profileObject, "player_data.perks.unbridled_rage");
                    case "healer" -> getValueFromProfile(profileObject, "player_data.perks.heart_of_gold");
                    case "mage" -> getValueFromProfile(profileObject, "player_data.perks.cold_efficiency");
                    case "tank" -> getValueFromProfile(profileObject, "player_data.perks.diamond_in_the_rough");
                    default -> null;
                };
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

        runsNeeded = switch (floor) {
            case "f0" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[0] * modifiers);
            case "f1" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[1] * modifiers);
            case "f2" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[2] * modifiers);
            case "f3" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[3] * modifiers);
            case "f4" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[4] * modifiers);
            case "f5" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[5] * modifiers);
            case "f6" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[6] * modifiers);
            case "f7" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[7] * modifiers);
            case "m1" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[8] * modifiers);
            case "m2" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[9] * modifiers);
            case "m3" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[10] * modifiers);
            case "m4" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[11] * modifiers);
            case "m5" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[12] * modifiers);
            case "m6" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[13] * modifiers);
            case "m7" -> xpLeft / (Dungeons.BASE_EXP_PER_RUN[14] * modifiers);
            default -> -1;
        };
        return runsNeeded;
    }

    public static String getBestiaryProgress(JsonObject profileObject, String bestiaryQuery) {
        JsonElement bestiaryKills = getValueFromProfile(profileObject, "bestiary.kills");

        if (bestiaryData == null) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        "https://raw.githubusercontent.com/NotEnoughUpdates/NotEnoughUpdates-REPO/master/constants/bestiary.json"))
                        .GET()
                        .timeout(Duration.ofSeconds(10))
                        .build();
                bestiaryData = JsonParser.parseString(KungClient.CLIENT
                                .send(request, HttpResponse.BodyHandlers.ofString())
                                .body())
                        .getAsJsonObject();
            } catch (Exception e) {
                LOGGER.error("Exception when trying to fetch bestiary data", e);
                return "Bestiary data unavailable";
            }
        }

        List<JsonObject> allMobs = new ArrayList<>();
        for (String island : bestiaryData.keySet()) {
            JsonObject islObj = bestiaryData.get(island).getAsJsonObject();
            if (islObj.has("name")) {
                if (islObj.get("name").getAsString().equals("Private Island")) {
                    continue;
                }
                JsonArray mobs;
                if (islObj.has("mobs")) {
                    mobs = islObj.get("mobs").getAsJsonArray();
                    for (JsonElement mob : mobs) {
                        allMobs.add(mob.getAsJsonObject());
                    }
                } else if (islObj.has("hasSubcategories")
                        && islObj.get("hasSubcategories").getAsBoolean()) {
                    for (String s : islObj.keySet()) {
                        if (islObj.get(s) instanceof JsonObject subcategory
                                && subcategory.getAsJsonObject().has("mobs")) {
                            mobs = subcategory.get("mobs").getAsJsonArray();
                            for (JsonElement mob : mobs) {
                                allMobs.add(mob.getAsJsonObject());
                            }
                        }
                    }
                }
            }
        }
        List<JsonObject> matchingMobs = new ArrayList<>(dings(allMobs, bestiaryQuery));

        StringBuilder response = new StringBuilder();
        if (matchingMobs.size() > 5) {
            response = new StringBuilder(
                    matchingMobs.size() + " mobs found matching \"" + bestiaryQuery + "\", be more specific");
        } else if (matchingMobs.size() > 1) {
            response.append("Found following mobs: ");
            for (JsonObject mob : matchingMobs) {
                response.append(removeColorCodes(mob.get("name").getAsString())).append(", ");
            }
            response.append("be more specific");
        } else if (matchingMobs.isEmpty()) {
            response.append("No mobs matching \"").append(bestiaryQuery).append("\" found");
        } else {
            int totalKills = 0;
            JsonObject mob = matchingMobs.getFirst().getAsJsonObject();
            String bracketType = null;
            if (mob.has("bracketType")) {
                bracketType = mob.get("bracketType").getAsString();
            }
            for (JsonElement mobVariant : mob.get("mobs").getAsJsonArray()) {
                if (bestiaryKills != null) {
                    JsonElement jse = bestiaryKills.getAsJsonObject().get(mobVariant.getAsString());
                    if (jse != null) {
                        totalKills += jse.getAsInt();
                    }
                }
            }
            int currentTier = 0;
            int killsForNextBracket = 0;
            int killsToMax = 0;
            if (mob.has("bracket")) {
                int bracket = mob.get("bracket").getAsInt();
                int cap = mob.get("cap").getAsInt();

                JsonArray bracketThresholds;
                if (bracketType != null && bracketType.equals("CRITTERS")) {
                    bracketThresholds = bestiaryData
                            .get("bracketSets")
                            .getAsJsonObject()
                            .get("CRITTERS")
                            .getAsJsonObject()
                            .get(bracket + "")
                            .getAsJsonArray();
                } else {
                    bracketThresholds = bestiaryData
                            .get("brackets")
                            .getAsJsonObject()
                            .get(bracket + "")
                            .getAsJsonArray();
                }

                for (JsonElement i : bracketThresholds) {
                    if (i.getAsInt() <= totalKills) {
                        currentTier++;
                    } else {
                        killsForNextBracket = i.getAsInt() - totalKills;
                        break;
                    }
                }
                killsToMax = cap - totalKills;

                response.append(" | ")
                        .append(removeColorCodes(
                                matchingMobs.getFirst().get("name").getAsString()))
                        .append(": ")
                        .append(String.format(Locale.US, "%,d", totalKills))
                        .append(" kills");
                if (killsToMax > 0) {
                    response.append(" | Lvl ")
                            .append(currentTier)
                            .append(" | ")
                            .append(String.format(Locale.US, "%,d", killsForNextBracket))
                            .append(" to next | ")
                            .append(String.format(Locale.US, "%,d", killsToMax))
                            .append(" to max");
                }
            }
        }

        return response.toString();
    }

    private static List<JsonObject> dings(List<JsonObject> mobs, String search) {
        List<JsonObject> list = new ArrayList<>();
        search = cleanUpString(search);
        for (JsonObject mob : mobs) {
            String mobName = cleanUpString(mob.get("name").getAsString());
            if (mobName.equals(search)) {
                return List.of(mob);
            }
            if (namesMatch(search, mobName)) {
                list.add(mob);
            }
        }
        return list;
    }

    private static String cleanUpString(String s) {
        return removeColorCodes(s).replace("'", "").replace("-", " ").toLowerCase(Locale.ROOT);
    }

    private static String removeColorCodes(String s) {
        return s.replaceAll("§.", "");
    }

    private static boolean namesMatch(String search, String target) {
        String[] splitSearch = search.split("\\s+");
        String[] splitTarget = target.split("\\s+");

        int searchIndex = 0;
        // Fixes search index
        // Iterates over Target Name
        // If all search words have been found, the names match
        // If you exit the loop and the search index has not yet reached the end
        // Search and Target dont match
        for (String s : splitTarget) {
            if (s.startsWith(splitSearch[searchIndex])) {
                searchIndex++;
                if (searchIndex == splitSearch.length) {
                    return true;
                }
            }
        }
        return false;
    }
}
