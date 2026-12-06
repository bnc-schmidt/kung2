package beng.kung.client;

import beng.kung.client.config.KungConfig;
import beng.kung.client.features.chatCommands.ChatCommands;
import beng.kung.client.features.chatShortcuts.ChatShortcuts;
import beng.kung.client.features.kungCommands.KungCommands;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KungClient implements ClientModInitializer {
    public static final String MOD_ID = "kung";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private int clientTicks;

    @Override
    public void onInitializeClient() {
        KungConfig.init();
        new ChatShortcuts();
        new ChatCommands();
        KungChatter.init();
        KungCommands.init();
        CompletableFuture.runAsync(ServerSession::signIn, ServerSession.EXECUTOR);
    }
}
