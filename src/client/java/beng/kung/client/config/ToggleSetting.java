package beng.kung.client.config;

public class ToggleSetting extends Setting {
    protected boolean isActivated = false;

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
        return this;
    }
}
