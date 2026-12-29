package beng.kung.client.config;

import beng.kung.client.Channel;
import beng.kung.client.features.util.chatChannels.ChatChannelReader;
import beng.kung.client.features.util.chatChannels.ChatChannelTabs;
import beng.kung.client.features.util.peekChat.PeekChat;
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

    // <editor-fold desc="Chat Commands">
    public static final Feature CHAT_COMMANDS = new Feature("Chat Commands");
    public static final CommandSetting CMD_KUNG = new CommandSetting("!kung");
    public static final CommandSetting CMD_BESTIARY = new CommandSetting("!be");
    public static final CommandSetting CMD_CATA = new CommandSetting("Cata");
    public static final GroupSetting YEARLY_EVENTS = new GroupSetting("Yearly Events");
    public static final CommandSetting YOTP = new CommandSetting("YOTP");
    public static final CommandSetting YOTS = new CommandSetting("YOTS");
    public static final CommandSetting YOTW = new CommandSetting("YOTW");
    public static final GroupSetting SPECIAL_MAYORS = new GroupSetting("Special Mayors");
    public static final CommandSetting JERRY = new CommandSetting("Jerry");
    public static final CommandSetting DERPY = new CommandSetting("Derpy");
    public static final CommandSetting SCORP = new CommandSetting("Scorpius");
    // </editor-fold>
    public static final Feature COMMAND_SHORTCUTS = new Feature("Command Shortcuts");
    // <editor-fold desc="Peek Chat">
    public static final Feature PEEK_CHAT = new Feature("Peek Chat");
    public static final KeybindSetting KEYBIND_PEEK_CHAT = new KeybindSetting("Peek Chat", PeekChat.PEEK_CHAT_KEYBIND);
    public static final NumberSetting SCROLL_DISTANCE = new NumberSetting("Scroll distance", 1, 1, 20, true);
    // </editor-fold>
    // <editor-fold desc="Chat Channels">
    public static final Feature CHAT_CHANNELS = new Feature("Chat Channels", updateChatFilter);
    public static final GroupSetting CHAT_CHANNEL_OVERLAY = new GroupSetting("Chat Channel Overlay", true);
    public static final NumberSetting CHAT_CHANNEL_OVERLAY_POS_X = new NumberSetting("x", 0, -200, 2000, true);
    public static final NumberSetting CHAT_CHANNEL_OVERLAY_POS_Y = new NumberSetting("y", 0, -200, 2000, true);
    public static final GroupSetting CHAT_TAB_BUTTONS = new GroupSetting("Chat Tab buttons", true, updateChatFilter);
    public static final ToggleSetting ALL_CHAT_SHOWS_PARTY = new ToggleSetting("Party", updateChatFilter);
    public static final ToggleSetting ALL_CHAT_SHOWS_GUILD = new ToggleSetting("Guild", updateChatFilter);
    public static final ToggleSetting ALL_CHAT_SHOWS_DM = new ToggleSetting("DM", updateChatFilter);
    public static final ToggleSetting ALL_CHAT_SHOWS_COOP = new ToggleSetting("Co-op", updateChatFilter);
    public static final ToggleSetting ALL_CHAT_SHOWS_OFFICER = new ToggleSetting("Officer", updateChatFilter);
    // </editor-fold>
    // <editor-fold desc="Performance Hud">
    public static final Feature PERFORMANCE_HUD = new Feature("Performance Hud");
    public static final NumberSetting PERFORMANCE_HUD_POS_X = new NumberSetting("x", 0, -200, 2000);
    public static final NumberSetting PERFORMANCE_HUD_POS_Y = new NumberSetting("y", 0, -200, 2000);
    public static final ToggleSetting SHOW_FPS = new ToggleSetting("Show Fps");
    public static final ToggleSetting SHOW_TPS = new ToggleSetting("Show Tps");
    public static final ToggleSetting SHOW_PING = new ToggleSetting("Show Ping");
    public static final GroupSetting GRAPHS = new GroupSetting("Graphs", true);
    public static final ToggleSetting GRAPH_FPS = new ToggleSetting("Graph Fps");
    public static final ToggleSetting GRAPH_TPS = new ToggleSetting("Graph Tps");
    public static final ToggleSetting GRAPH_PING = new ToggleSetting("Graph Ping");
    public static final NumberSetting PERFORMANCE_REFRESH_RATE =
            new NumberSetting("Refresh Rate (ticks)", 5, 1, 20, true);
    // </editor-fold>
    // <editor-fold desc="Sack Tracker">
    public static final Feature SACK_TRACKER = new Feature("Sack Tracker");
    public static final NumberSetting SACK_TRACKER_POS_X = new NumberSetting("x", 0, -200, 2000);
    public static final NumberSetting SACK_TRACKER_POS_Y = new NumberSetting("y", 0, -200, 2000);
    public static final ToggleSetting SACK_TRACKER_TITLE = new ToggleSetting("Title on goal completed");
    public static final ToggleSetting SACK_TRACKER_SOUND = new ToggleSetting("Sound on goal completed");
    // </editor-fold>
    // <editor-fold desc="Rag Timer">
    public static final Feature RAG_TIMER = new Feature("Rag Timer");
    public static final NumberSetting RAG_TIMER_POS_X = new NumberSetting("x", 0, -200, 2000);
    public static final NumberSetting RAG_TIMER_POS_Y = new NumberSetting("y", 0, -200, 2000);
    // </editor-fold>
    public static final Feature CHAT_EMOTES = new Feature("Chat Emotes");
    // <editor-fold desc="Mineshaft Finder">
    public static final Feature MINESHAFT_FINDER = new Feature("Mineshaft Finder");
    // </editor-fold>
    public static final Feature DONT_SNAP_MOUSE_ON_TAB_OUT = new Feature("Stop mouse recenter on alt+tab");

    public static void init() {
        categories.add(new Category("Dungeons"));
        categories.add(new Category("Foraging"));
        categories.add(new Category("Farming"));
        categories.add(new Category("Combat"));
        categories.add(new Category("Mining").add(MINESHAFT_FINDER));
        categories.add(new Category("Util")
                .add(CHAT_COMMANDS
                        .add(new ToggleSetting(Channel.PARTY.channelName).setActivated(true))
                        .add(new ToggleSetting(Channel.GUILD.channelName).setActivated(true))
                        .add(new ToggleSetting(Channel.ALL.channelName))
                        .add(new ToggleSetting(Channel.DM.channelName))
                        .add(new ToggleSetting(Channel.COOP.channelName))
                        .add(new ToggleSetting(Channel.OFFICER.channelName))
                        .add(CMD_KUNG.setActivated(true))
                        .add(CMD_BESTIARY.setActivated(true))
                        .add(CMD_CATA.setActivated(true))
                        .add(YEARLY_EVENTS
                                .add(YOTP.setActivated(true))
                                .add(YOTW.setActivated(true))
                                .add(YOTS.setActivated(true))
                                .setActivated(true))
                        .add(SPECIAL_MAYORS
                                .add(JERRY.setActivated(true))
                                .add(DERPY.setActivated(true))
                                .add(SCORP.setActivated(true))
                                .setActivated(true)))
                .add(COMMAND_SHORTCUTS)
                .add(PEEK_CHAT.add(KEYBIND_PEEK_CHAT).add(SCROLL_DISTANCE))
                .add(CHAT_CHANNELS
                        .add(CHAT_CHANNEL_OVERLAY
                                .setActivated(true)
                                .add(CHAT_CHANNEL_OVERLAY_POS_X)
                                .add(CHAT_CHANNEL_OVERLAY_POS_Y))
                        .add(CHAT_TAB_BUTTONS
                                .setActivated(true)
                                .add(ALL_CHAT_SHOWS_PARTY.setActivated(true))
                                .add(ALL_CHAT_SHOWS_GUILD.setActivated(true))
                                .add(ALL_CHAT_SHOWS_DM.setActivated(true))
                                .add(ALL_CHAT_SHOWS_COOP.setActivated(true))
                                .add(ALL_CHAT_SHOWS_OFFICER.setActivated(true))))
                .add(PERFORMANCE_HUD
                        .add(PERFORMANCE_HUD_POS_X)
                        .add(PERFORMANCE_HUD_POS_Y)
                        .add(SHOW_TPS.setActivated(true))
                        .add(SHOW_FPS.setActivated(true))
                        .add(SHOW_PING.setActivated(true))
                        .add(GRAPHS.add(GRAPH_TPS.setActivated(true))
                                .add(GRAPH_FPS)
                                .add(GRAPH_PING))
                        .add(PERFORMANCE_REFRESH_RATE))
                .add(SACK_TRACKER
                        .add(SACK_TRACKER_POS_X)
                        .add(SACK_TRACKER_POS_Y)
                        .add(SACK_TRACKER_TITLE.setActivated(true))
                        .add(SACK_TRACKER_SOUND.setActivated(true)))
                .add(RAG_TIMER.add(RAG_TIMER_POS_X).add(RAG_TIMER_POS_Y))
                .add(CHAT_EMOTES)
                .add(DONT_SNAP_MOUSE_ON_TAB_OUT));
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
            LOGGER.error("Exception when trying to save config.", e);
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
            LOGGER.error("Exception when trying to load config.", e);
        }
    }
}
