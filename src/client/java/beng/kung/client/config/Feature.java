package beng.kung.client.config;

import java.util.ArrayList;
import java.util.List;

public class Feature extends ToggleSetting {
    private List<Setting> settings = new ArrayList<Setting>();

    public Feature(String name) {
        super(name);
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
}
