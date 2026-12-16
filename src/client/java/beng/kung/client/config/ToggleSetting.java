package beng.kung.client.config;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import net.minecraft.util.Util;

public class ToggleSetting extends Setting {
    protected boolean isActivated = false;

    protected long timestamp;
    protected Consumer<Integer> runOnToggle;

    public ToggleSetting(String name) {
        super(name);
    }

    public ToggleSetting(String name, Consumer<Integer> runOnToggle) {
        super(name);
        this.runOnToggle = runOnToggle;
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
        if (runOnToggle != null) {
            runOnToggle.accept(null);
        }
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
