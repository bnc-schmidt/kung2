package beng.kung.client.config;

import beng.kung.client.Channel;
import beng.kung.client.features.chatChannels.ChatChannelReader;
import beng.kung.client.features.chatChannels.ChatChannelTabs;
import beng.kung.client.features.peekChat.PeekChat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KungConfig {
    public static final Logger LOGGER = LoggerFactory.getLogger(KungConfig.class);

    private static List<Category> categories = new ArrayList<Category>();

    private static final Consumer<Integer> updateChatFilter = (i) -> {
        ChatChannelTabs.switchChannel(ChatChannelTabs.getSelectedChannel());
    };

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
    public static final KeybindSetting keybindSettingPeekChat = new KeybindSetting("Peek Chat", PeekChat.KEYBIND_NAME);
    public static final Feature featChatChannels = new Feature("Chat Channels", updateChatFilter);
    public static final ToggleSetting toggleSettingChatChannelOverlay = new ToggleSetting("Chat Channel Overlay");
    public static final NumberSetting numberSettingChatChannelOverlayPosX = new NumberSetting("x", 4, -200, 2000, true);
    public static final NumberSetting numberSettingChatChannelOverlayPosY =
            new NumberSetting("y", 450, -200, 1080, true);
    public static final GroupSetting groupSettingChatTabButtons =
            new GroupSetting("Chat Tab buttons", true, updateChatFilter);
    public static final ToggleSetting toggleSettingAllChatShowsParty = new ToggleSetting("Party", updateChatFilter);
    public static final ToggleSetting toggleSettingAllChatShowsGuild = new ToggleSetting("Guild", updateChatFilter);
    public static final ToggleSetting toggleSettingAllChatShowsDM = new ToggleSetting("DM", updateChatFilter);
    public static final ToggleSetting toggleSettingAllChatShowsCOOP = new ToggleSetting("Co-op", updateChatFilter);
    public static final ToggleSetting toggleSettingAllChatShowsOfficer = new ToggleSetting("Officer", updateChatFilter);
    public static final NumberSetting numberSettingScrollDistance =
            new NumberSetting("Scroll distance", 1, 1, 20, true);

    public static void init() {
        categories.add(new Category("Dungeons"));
        categories.add(new Category("Foraging"));
        categories.add(new Category("Farming"));
        categories.add(new Category("Combat"));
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
                .add(featPeekChat.add(keybindSettingPeekChat).add(numberSettingScrollDistance))
                .add(featChatChannels
                        .add(toggleSettingChatChannelOverlay.setActivated(true))
                        .add(numberSettingChatChannelOverlayPosX)
                        .add(numberSettingChatChannelOverlayPosY)
                        .add(groupSettingChatTabButtons
                                .setActivated(true)
                                .add(toggleSettingAllChatShowsParty.setActivated(true))
                                .add(toggleSettingAllChatShowsGuild.setActivated(true))
                                .add(toggleSettingAllChatShowsDM.setActivated(true))
                                .add(toggleSettingAllChatShowsCOOP.setActivated(true))
                                .add(toggleSettingAllChatShowsOfficer.setActivated(true)))));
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

        if (ChatChannelReader.getCurrentChatChannel() != null) {
            root.addProperty("chat_channel", ChatChannelReader.getCurrentChatChannel().channelName);
            if (ChatChannelReader.getCurrentChatChannel() == Channel.DM) {
                root.addProperty("player", ChatChannelReader.getPlayerNameForDM());
                root.addProperty(
                        "conversation_end",
                        ChatChannelReader.getConversationEnd().toEpochMilli());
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
            if (json.has("chat_channel")) {
                ChatChannelReader.setCurrentChatChannel(
                        Channel.getChannelFromName(json.get("chat_channel").getAsString()));
                if (ChatChannelReader.getCurrentChatChannel() == Channel.DM) {
                    if (json.has("player")) {
                        ChatChannelReader.setPlayerNameForDM(json.get("player").getAsString());
                    }
                    if (json.has("conversation_end")) {
                        ChatChannelReader.setConversationEnd(Instant.ofEpochMilli(
                                json.get("conversation_end").getAsLong()));
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Exception when trying to load config: " + e);
        }
    }
}
