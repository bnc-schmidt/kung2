package beng.kung.client;

import beng.kung.client.config.KungConfig;
import beng.kung.client.features.chatCommands.ChatCommands;
import beng.kung.client.features.chatCommands.Time;
import beng.kung.client.features.chatShortcuts.ChatShortcuts;
import beng.kung.client.features.kungCommands.KungCommands;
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
        LOGGER.info(Time.getCurrentYear() + "");
        LOGGER.info(Time.getCurrentMonth() + "");
        LOGGER.info(Time.getCurrentDayOfMonth() + "");
    }
}
