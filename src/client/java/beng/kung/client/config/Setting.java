package beng.kung.client.config;

import com.google.gson.JsonObject;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Setting {
    protected final Logger LOGGER = LoggerFactory.getLogger(this.getClass());
    protected String name;
    protected Feature parent;

    public Setting(String name) {
        this.name = name;
    }

    public Setting(String name, Feature parent) {
        this.name = name;
        this.parent = parent;
    }

    public void setParent(Feature parent) {
        this.parent = parent;
    }

    public Feature getParent() {
        return parent;
    }

    public String getName() {
        return name;
    }

    public List<Setting> getChildren() {
        return List.of();
    }

    public abstract JsonObject save();

    public abstract void load(JsonObject json);
}
