package beng.kung.client.config;

import beng.kung.client.Channel;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public class CommandSetting extends ToggleSetting {
    protected ToggleSetting useGlobal;
    protected List<ToggleSetting> channels = new ArrayList<ToggleSetting>();

    public CommandSetting(String name) {
        super(name);
        useGlobal = new ToggleSetting("Use Global") {
            @Override
            public ToggleSetting setActivated(boolean activated) {
                isActivated = activated;
                if (!activated && channels.isEmpty()) copyFromParent();
                return this;
            }
        }.setActivated(true);
    }

    @Override
    public List<Setting> getChildren() {
        List<Setting> shownSettings = new ArrayList<Setting>();
        shownSettings.add(useGlobal);
        if (!useGlobal.isActivated()) {
            shownSettings.addAll(channels);
        }
        return shownSettings;
    }

    public void copyFromParent() {
        List<Setting> parentSettings = parent.getSettings();
        for (Setting s : parentSettings) {
            if (s instanceof ToggleSetting && !(s instanceof CommandSetting) && !(s instanceof GroupSetting)) {
                channels.add(((ToggleSetting) s).copy());
            }
        }
    }

    public boolean isChannelEnabled(Channel channel) {
        if (useGlobal.isActivated()) {
            for (Setting s : parent.getSettings()) {
                if (s instanceof ToggleSetting && !(s instanceof CommandSetting)) {
                    if (s.getName().equals(channel.channelName)) {
                        return ((ToggleSetting) s).isActivated();
                    }
                }
            }
        } else {
            for (ToggleSetting ts : channels) {
                if (ts.getName().equals(channel.channelName)) {
                    return ts.isActivated();
                }
            }
        }
        return false;
    }

    @Override
    public JsonObject save() {
        JsonObject json = super.save();
        json.add(useGlobal.getName(), useGlobal.save());
        for (Setting setting : channels) {
            json.add(setting.getName(), setting.save());
        }
        return json;
    }

    @Override
    public void load(JsonObject json) {
        super.load(json);
        if (json.has(useGlobal.getName())) {
            useGlobal.load(json.getAsJsonObject(useGlobal.getName()));
        }
        if (json.size() > 2 && channels.isEmpty()) {
            copyFromParent();
        }
        for (Setting setting : channels) {
            if (json.has(setting.getName())) {
                setting.load(json.getAsJsonObject(setting.getName()));
            }
        }
    }
}
