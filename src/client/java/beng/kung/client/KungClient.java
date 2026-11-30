package beng.kung.client;

import beng.kung.client.features.chatCommands.ChatCommands;
import beng.kung.client.features.chatShortcuts.ChatShortcuts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;

public class KungClient implements ClientModInitializer {
	public static final String MOD_ID = "kung";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private int clientTicks;

	@Override
	public void onInitializeClient() {
		new ChatShortcuts();
		new ChatCommands();
		KungChatter.init();
	}
}