package beng.kung.client.config;

import java.util.ArrayList;
import java.util.List;

public class GroupSetting extends Setting {
    protected List<Setting> subSettings = new ArrayList<Setting>();

    public GroupSetting(String name) {
        super(name);
    }

    public List<Setting> getSubSettings() {
        return subSettings;
    }

    public GroupSetting add(Setting setting) {
        subSettings.add(setting);
        return this;
    }
}
