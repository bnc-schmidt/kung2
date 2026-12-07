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
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import net.minecraft.nbt.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProfileData {
    public static final Logger LOGGER = LoggerFactory.getLogger(ProfileData.class);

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

    public static JsonObject getProfile(String UUID, String profileName) {
        String profiles = ServerSession.get("/hypixel/profiles?uuid=" + UUID);
        if (profiles == null) {
            return null;
        }
        JsonArray profileArray =
                JsonParser.parseString(profiles).getAsJsonObject().getAsJsonArray("profiles");
        for (JsonElement profile : profileArray) {
            JsonObject selectedProfile = profile.getAsJsonObject();
            if (profileName == null) {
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
}
