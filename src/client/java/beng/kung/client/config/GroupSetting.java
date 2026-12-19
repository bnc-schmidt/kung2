package beng.kung.client.config;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GroupSetting extends ToggleSetting {
    protected List<Setting> subSettings = new ArrayList<Setting>();
    protected boolean hideChildrenOnClose = false;

    public GroupSetting(String name) {
        super(name);
    }

    public GroupSetting(String name, boolean hideChildrenOnClose) {
        super(name);
        this.hideChildrenOnClose = hideChildrenOnClose;
    }

    public GroupSetting(String name, boolean hideChildrenOnClose, Consumer<Integer> runOnToggle) {
        super(name, runOnToggle);
        this.hideChildrenOnClose = hideChildrenOnClose;
    }

    @Override
    public List<Setting> getChildren() {
        if (hideChildrenOnClose && !isActivated()) {
            return List.of();
        }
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

    @Override
    public GroupSetting setActivated(boolean activated) {
        super.setActivated(activated);
        return this;
    }

    public GroupSetting add(Setting setting) {
        subSettings.add(setting);
        return this;
    }
}
