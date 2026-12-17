package beng.kung.client.config;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Feature extends ToggleSetting {
    private List<Setting> settings = new ArrayList<Setting>();

    public Feature(String name) {
        super(name);
    }

    public Feature(String name, Consumer<Integer> runOnToggle) {
        super(name, runOnToggle);
    }

    public List<Setting> getSettings() {
        return settings;
    }

    public Feature add(Setting setting) {
        setting.setParent(this);
        settings.add(setting);
        return this;
    }

    @Override
    public List<Setting> getChildren() {
        return settings;
    }

    @Override
    public JsonObject save() {
        JsonObject json = super.save();
        for (Setting setting : settings) {
            json.add(setting.name, setting.save());
        }
        return json;
    }

    @Override
    public void load(JsonObject json) {
        super.load(json);
        for (Setting setting : settings) {
            if (json.has(setting.getName())) {
                setting.load(json.getAsJsonObject(setting.getName()));
            }
        }
    }
}
