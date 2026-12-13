package beng.kung.client.config;

import com.google.gson.JsonObject;

public class NumberSetting extends Setting {
    protected double value = 25;
    protected double minimum = 0;
    protected double maximum = 100;
    protected boolean onlyIntegers = false;

    public NumberSetting(String name) {
        super(name);
    }

    public NumberSetting(String name, double value, double minimum, double maximum) {
        this(name, value, minimum, maximum, false);
    }

    public NumberSetting(String name, double value, double minimum, double maximum, boolean onlyIntegers) {
        super(name);
        this.value = value;
        this.minimum = minimum;
        this.maximum = maximum;
        this.onlyIntegers = onlyIntegers;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        if (onlyIntegers) {
            value = Math.round(value);
        }
        this.value = value;
    }

    public void setValue(String valueString) throws NumberFormatException {
        if (onlyIntegers) {
            setValue(Integer.parseInt(valueString));
        } else {
            setValue(Double.parseDouble(valueString));
        }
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

    public String getValueString() {
        return (onlyIntegers) ? "" + (int) (Math.round(value)) : "" + value;
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("val", value);
        return json;
    }

    @Override
    public void load(JsonObject json) {
        if (json.has("val")) {
            setValue(json.get("val").getAsDouble());
        }
    }
}
