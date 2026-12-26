package beng.kung.client.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class JsonHelper {

    public static JsonElement getValueFromJsonObject(JsonObject jsonObject, String pathToValue) {
        String[] partsOfThePath = pathToValue.split("\\.");
        JsonElement current = jsonObject;
        for (String part : partsOfThePath) {
            if (current == null || !current.isJsonObject()) {
                return null;
            }
            current = current.getAsJsonObject().get(part);
        }
        return current;
    }
}
