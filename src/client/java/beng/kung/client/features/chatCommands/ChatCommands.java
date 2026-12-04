package beng.kung.client.features.chatCommands;

import beng.kung.client.KungChatter;
import beng.kung.client.config.KungConfig;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatCommands {
    public static final Logger LOGGER = LoggerFactory.getLogger(ChatCommands.class);

    public ChatCommands() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (KungConfig.featChatCommands.isActivated()) {
                try {
                    String cleanMsg = message.getString();
                    LOGGER.info(cleanMsg);
                    cleanMsg = cleanMsg.replaceAll("§.", "");
                    LOGGER.info(cleanMsg);
                    // Filters the timestamp from Chat Patches which can be either [hh:mm:ss] or
                    // [hh:mm] at
                    // the start of a line
                    cleanMsg = cleanMsg.replaceAll("^\\[\\d{1,2}:\\d{2}(:\\d{2})?]\\s*", "");
                    LOGGER.info(cleanMsg);
                    String[] parts = cleanMsg.split(": !", 2);
                    if (parts.length > 1) {
                        String source = parts[0];
                        String cmd = parts[1];
                        if (cmd.equals("kung")) {
                            if (!KungConfig.commandSettingKung.isActivated()) return;
                            int channelType = 0;
                            if (source.startsWith("Guild > ")) {
                                channelType = 1;
                            } else if (source.startsWith("Party >")) {
                                channelType = 2;
                            } else if (source.startsWith("From ") || source.startsWith("To ")) {
                                channelType = 3;
                            } else if (source.startsWith("Co-op > ")) {
                                channelType = 4;
                            } else if (source.startsWith("Officer > ")) {
                                channelType = 5;
                            }
                            String channel = "";
                            String response = "";
                            switch (channelType) {
                                case 0:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("All Chat")) return;
                                    channel += KungChatter.ALL_CHAT;
                                    break;
                                case 1:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("Guild")) return;
                                    channel += KungChatter.GUILD_CHAT;
                                    break;
                                case 2:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("Party")) return;
                                    channel += KungChatter.PARTY_CHAT;
                                    break;
                                case 3:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("DMs")) return;
                                    parts = source.split(" ");
                                    channel += "msg " + parts[parts.length - 1] + " ";
                                    break;
                                case 4:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("Co-op")) return;
                                    channel += KungChatter.COOP_CHAT;
                                    break;
                                case 5:
                                    if (!KungConfig.commandSettingKung.isChannelEnabled("Officer")) return;
                                    channel += KungChatter.OFFICER_CHAT;
                                    break;
                                default:
                                    LOGGER.info("No source channel found");
                                    return;
                            }
                            String modVersion = FabricLoader.getInstance()
                                    .getModContainer("kung")
                                    .map(container ->
                                            container.getMetadata().getVersion().getFriendlyString())
                                    .orElse("unknown");
                            response += "v" + modVersion + " | Currently under development, not publicly accessible";
                            KungChatter.sendMessageInChannel(response, channel);
                        }
                    }
                } catch (Exception e) {
                    LOGGER.error("Exception in ChatCommands", e);
                }
            }
        });
    }
}
