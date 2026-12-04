package beng.kung.client.features.chatCommands;

import beng.kung.client.KungChatter;
import beng.kung.client.config.Channel;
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
                    cleanMsg = cleanMsg.replaceAll("§.", "");
                    // Filters the timestamp from Chat Patches which can be either [hh:mm:ss] or
                    // [hh:mm] at
                    // the start of a line
                    cleanMsg = cleanMsg.replaceAll("^\\[\\d{1,2}:\\d{2}(:\\d{2})?]\\s*", "");
                    String[] parts = cleanMsg.split(":", 2);
                    if (parts.length > 1) {
                        if (parts[1].startsWith(" !")) {
                            parts[1] = parts[1].replaceFirst(" !", "");
                            String source = parts[0];
                            String cmd = parts[1];
                            Channel channel = extractChannel(source);
                            if (channel != null) {
                                executeCommand(cmd, source, channel);
                            }
                        }
                    }
                } catch (Exception e) {
                    LOGGER.error("Exception in ChatCommands", e);
                }
            }
        });
    }

    public void executeCommand(String command, String source, Channel channel) {
        String receipient = "";
        if (channel == Channel.DM) {
            String[] parts = source.split(" ");
            receipient = parts[parts.length - 1] + " ";
        }
        switch (command) {
            case "kung":
                if (KungConfig.commandSettingKung.isActivated()
                        && KungConfig.commandSettingKung.isChannelEnabled(channel)) {
                    kungVersionCommand(channel, receipient);
                }
                break;
            case "yotp":
            case "yotw":
            case "yots":
            case "jerry":
            case "derpy":
            case "scorp":
        }
    }

    public Channel extractChannel(String source) {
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
        switch (channelType) {
            case 0:
                return Channel.ALL;
            case 1:
                return Channel.GUILD;
            case 2:
                return Channel.PARTY;
            case 3:
                return Channel.DM;
            case 4:
                return Channel.COOP;
            case 5:
                return Channel.OFFICER;
            default:
                LOGGER.info("No source channel found");
                return null;
        }
    }

    public void kungVersionCommand(Channel channel, String receipient) {
        String response = "";
        String modVersion = FabricLoader.getInstance()
                .getModContainer("kung")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        response += "v" + modVersion + " | Currently under development, not publicly accessible";
        KungChatter.sendMessageInChannel(response, channel.sendCommand + receipient);
    }
}
