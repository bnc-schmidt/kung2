package beng.kung.client.config;

import com.google.gson.JsonObject;

public class ChoiceSetting extends Setting {
    public ChoiceSetting(String name) {
        super(name);
    }

    @Override
    public JsonObject save() {
        return null;
    }

    @Override
    public void load(JsonObject json) {}
}
