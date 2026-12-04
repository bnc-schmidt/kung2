package beng.kung.client.config;

import com.google.gson.JsonObject;

public class TextSetting extends Setting {
    protected String contents;

    public TextSetting(String name, String contents) {
        super(name);
        this.contents = contents;
    }

    public String getContents() {
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("text", contents);
        return json;
    }

    @Override
    public void load(JsonObject json) {
        if (json.has("text")) {
            setContents(json.get("text").getAsString());
        }
    }
}
