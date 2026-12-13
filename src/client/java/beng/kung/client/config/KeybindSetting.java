package beng.kung.client.config;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class KeybindSetting extends Setting {
    private String keyName;

    public KeybindSetting(String name, String keyName) {
        super(name);
        this.keyName = keyName;
    }

    public void changeKeybind(InputConstants.Key key) {
        getKeyMapping().setKey(key);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    public KeyMapping getKeyMapping() {
        return KeyMapping.get(keyName);
    }

    @Override
    public JsonObject save() {
        return new JsonObject();
    }

    @Override
    public void load(JsonObject json) {
        return;
    }
}
