package beng.kung.client.config;

import com.google.gson.JsonObject;

public class NumberSetting extends Setting {
    protected double value = 25;
    protected double minimum = 0;
    protected double maximum = 100;

    public NumberSetting(String name) {
        super(name);
    }

    public NumberSetting(String name, double value, double minimum, double maximum) {
        super(name);
        this.value = value;
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public double getMinimum() {
        return minimum;
    }

    public void setMinimum(double minimum) {
        this.minimum = minimum;
    }

    public double getMaximum() {
        return maximum;
    }

    public void setMaximum(double maximum) {
        this.maximum = maximum;
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("val", this.value);
        return json;
    }

    @Override
    public void load(JsonObject json) {
        if (json.has("val")) {
            setValue(json.get("val").getAsDouble());
        }
    }
}
