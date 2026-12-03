package beng.kung.client.config;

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
}
