package beng.kung.client.config;

import com.google.gson.JsonObject;
import net.minecraft.util.Util;

public class ToggleSetting extends Setting {
    protected boolean isActivated = false;

    protected long timestamp;

    public ToggleSetting(String name) {
        super(name);
    }

    public boolean isActivated() {
        return isActivated;
    }

    public ToggleSetting setActivated(boolean activated) {
        isActivated = activated;
        return this;
    }

    public ToggleSetting copy() {
        ToggleSetting copied = new ToggleSetting(this.name);
        copied.setActivated(isActivated);
        return copied;
    }

    public ToggleSetting toggle() {
        setActivated(!isActivated);
        timestamp = Util.getMillis();
        return this;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("on", isActivated);
        return json;
    }

    @Override
    public void load(JsonObject json) {
        if (json.has("on")) {
            setActivated(json.get("on").getAsBoolean());
        }
    }
}
