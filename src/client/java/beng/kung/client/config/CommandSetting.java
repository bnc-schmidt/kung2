package beng.kung.client.config;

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
            if (s instanceof ToggleSetting && !(s instanceof CommandSetting)) {
                channels.add(((ToggleSetting) s).copy());
            }
        }
    }

    public boolean isChannelEnabled(String channel) {
        if (useGlobal.isActivated()) {
            for (Setting s : parent.getSettings()) {
                if (s instanceof ToggleSetting && !(s instanceof CommandSetting)) {
                    if (s.getName().equals(channel)) {
                        return ((ToggleSetting) s).isActivated();
                    }
                }
            }
        } else {
            for (ToggleSetting ts : channels) {
                if (ts.getName().equals(channel)) {
                    return ts.isActivated();
                }
            }
        }
        return false;
    }
}
