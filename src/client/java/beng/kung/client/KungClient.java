package beng.kung.client;

import beng.kung.Kung;
import beng.kung.client.config.KungConfig;
import beng.kung.client.features.chatChannels.ChatChannelOverlay;
import beng.kung.client.features.chatChannels.ChatChannelReader;
import beng.kung.client.features.chatChannels.ChatChannelTabs;
import beng.kung.client.features.chatChannels.ChatChannelTabsOverlay;
import beng.kung.client.features.chatCommands.ChatCommands;
import beng.kung.client.features.chatShortcuts.ChatShortcuts;
import beng.kung.client.features.kungCommands.KungCommands;
import beng.kung.client.features.peekChat.PeekChat;
import beng.kung.client.features.performanceOverlay.PerformanceHud;
import beng.kung.client.features.performanceOverlay.PerformanceTracker;
import beng.kung.client.features.sackTracker.SackTracker;
import beng.kung.client.features.sackTracker.SackTrackerHud;
import beng.kung.client.player.ProfileTracker;
import beng.kung.client.player.Sacks;
import beng.kung.client.ui.KungHudElementRegistry;
import java.net.http.HttpClient;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KungClient implements ClientModInitializer {
    public static final String MOD_ID = "kung";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static KeyMapping.Category CATEGORY;

    public static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Kung-Network");
        thread.setDaemon(true);
        return thread;
    });
    public static final HttpClient CLIENT = HttpClient.newHttpClient();

    private int clientTicks;

    @Override
    public void onInitializeClient() {
        CATEGORY = KeyMapping.Category.register(Kung.id("kung_keybinds"));
        KungConfig.init();
        ProfileTracker.init();
        new ChatShortcuts();
        new ChatCommands();
        KungChatter.init();
        KungCommands.init();
        CompletableFuture.runAsync(ServerSession::signIn, KungClient.EXECUTOR);
        PeekChat.init();
        ChatChannelReader.init();
        ChatChannelTabs.init();
        ChatChannelTabsOverlay.init();
        KungHudElementRegistry.init();
        KungHudElementRegistry.register(new ChatChannelOverlay());
        KungHudElementRegistry.register(new PerformanceHud());
        KungHudElementRegistry.register(new SackTrackerHud());
        PerformanceTracker.init();
        Sacks.init();
        SackTracker.init();
        InstanceTracker.init();
    }
}
