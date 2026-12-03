package beng.kung.client.config;

import java.util.ArrayList;
import java.util.List;

public class KungConfig {
    private static List<Category> categories = new ArrayList<Category>();

    public static void init() {
        categories.add(new Category("Util")
                .add(new Feature("Chat Commands")
                        .add(new ToggleSetting("Party").setActivated(true))
                        .add(new ToggleSetting("Guild").setActivated(true))
                        .add(new ToggleSetting("All Chat"))
                        .add(new ToggleSetting("DMs"))
                        .add(new CommandSetting("!kung")))
                .add(new Feature("Command Shortcuts")));
    }

    public static List<Category> getCategories() {
        return categories;
    }
}
