package beng.kung.client.config;

import beng.kung.client.Channel;
import beng.kung.client.features.peekChat.PeekChat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KungConfig {
    public static final Logger LOGGER = LoggerFactory.getLogger(KungConfig.class);

    private static List<Category> categories = new ArrayList<Category>();

    public static final Feature featChatCommands = new Feature("Chat Commands");
    public static final CommandSetting commandSettingKung = new CommandSetting("!kung");
    public static final CommandSetting commandSettingBestiary = new CommandSetting("!be");
    public static final CommandSetting commandSettingCata = new CommandSetting("Cata");
    public static final GroupSetting groupSettingYearlyEvents = new GroupSetting("Yearly Events");
    public static final CommandSetting commandSettingYOTP = new CommandSetting("YOTP");
    public static final CommandSetting commandSettingYOTS = new CommandSetting("YOTS");
    public static final CommandSetting commandSettingYOTW = new CommandSetting("YOTW");
    public static final GroupSetting groupSettingSpecialMayors = new GroupSetting("Special Mayors");
    public static final CommandSetting commandSettingJerry = new CommandSetting("Jerry");
    public static final CommandSetting commandSettingDerpy = new CommandSetting("Derpy");
    public static final CommandSetting commandSettingScorp = new CommandSetting("Scorpius");
    public static final Feature featCommandShortcuts = new Feature("Command Shortcuts");
    public static final Feature featPeekChat = new Feature("Peek Chat");
    public static final Feature featChatChannels = new Feature("Chat Channels");
    public static final NumberSetting numberSettingScrollDistance =
            new NumberSetting("Scroll distance", 1, 1, 20, true);

    public static void init() {
        categories.add(new Category("Util")
                .add(featChatCommands
                        .add(new ToggleSetting(Channel.PARTY.channelName).setActivated(true))
                        .add(new ToggleSetting(Channel.GUILD.channelName).setActivated(true))
                        .add(new ToggleSetting(Channel.ALL.channelName))
                        .add(new ToggleSetting(Channel.DM.channelName))
                        .add(new ToggleSetting(Channel.COOP.channelName))
                        .add(new ToggleSetting(Channel.OFFICER.channelName))
                        .add(commandSettingKung.setActivated(true))
                        .add(commandSettingBestiary.setActivated(true))
                        .add(commandSettingCata.setActivated(true))
                        .add(groupSettingYearlyEvents
                                .add(commandSettingYOTP.setActivated(true))
                                .add(commandSettingYOTW.setActivated(true))
                                .add(commandSettingYOTS.setActivated(true))
                                .setActivated(true))
                        .add(groupSettingSpecialMayors
                                .add(commandSettingJerry.setActivated(true))
                                .add(commandSettingDerpy.setActivated(true))
                                .add(commandSettingScorp.setActivated(true))
                                .setActivated(true)))
                .add(featCommandShortcuts)
                .add(featPeekChat
                        .add(new KeybindSetting("Peek Chat", PeekChat.KEYBIND_NAME))
                        .add(numberSettingScrollDistance))
                .add(featChatChannels));
        load();
    }

    public static List<Category> getCategories() {
        return categories;
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Category cat : categories) {
            for (Feature feat : cat.getFeatures()) {
                root.add(feat.getName(), feat.save());
            }
        }

        Gson gson = (new GsonBuilder()).setPrettyPrinting().create();

        Path path = FabricLoader.getInstance().getConfigDir().resolve("kung");
        try {
            Files.createDirectories(path);
            Files.writeString(path.resolve("kung.json"), gson.toJson(root));
        } catch (Exception e) {
            LOGGER.error("Exception when trying to save config: " + e);
        }
    }

    public static void load() {
        try {
            Path path =
                    FabricLoader.getInstance().getConfigDir().resolve("kung").resolve("kung.json");
            if (!Files.exists(path)) return;
            String configContents = Files.readString(path);
            JsonObject json = JsonParser.parseString(configContents).getAsJsonObject();
            for (Category cat : categories) {
                for (Feature feat : cat.getFeatures()) {
                    if (json.has(feat.getName())) feat.load(json.getAsJsonObject(feat.getName()));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Exception when trying to load config: " + e);
        }
    }
}
