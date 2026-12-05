package beng.kung.client.config;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public class GroupSetting extends ToggleSetting {
    protected List<Setting> subSettings = new ArrayList<Setting>();

    public GroupSetting(String name) {
        super(name);
    }

    @Override
    public List<Setting> getChildren() {
        return subSettings;
    }

    @Override
    public JsonObject save() {
        JsonObject json = super.save();
        for (Setting setting : subSettings) {
            json.add(setting.getName(), setting.save());
        }
        return json;
    }

    @Override
    public void load(JsonObject json) {
        super.load(json);
        for (Setting setting : subSettings) {
            if (json.has(setting.getName())) {
                setting.load(json.getAsJsonObject(setting.getName()));
            }
        }
    }

    @Override
    public void setParent(Feature feature) {
        super.setParent(feature);
        for (Setting s : subSettings) {
            s.setParent(feature);
        }
    }

    public GroupSetting add(Setting setting) {
        subSettings.add(setting);
        return this;
    }
}
