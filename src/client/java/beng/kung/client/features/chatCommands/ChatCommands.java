package beng.kung.client.features.chatCommands;

import beng.kung.client.KungChatter;
import beng.kung.client.config.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.player.ProfileData;
import java.time.Instant;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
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
        String recipient = "";
        String[] commandAndArguments = command.trim().split("\\s+", 2);
        String keyword = commandAndArguments[0].toLowerCase(Locale.ROOT);
        Pattern levelKeywordPattern = Pattern.compile("^([a-z]+)(\\d+)$");
        String target = null;
        String[] flags = null;

        if (commandAndArguments.length > 1) {
            flags = commandAndArguments[1].split("\\s+-");
            if (!commandAndArguments[1].startsWith("-")) {
                target = flags[0];
                flags = Arrays.copyOfRange(flags, 1, flags.length);
            } else {
                flags[0] = flags[0].replaceFirst("-", "");
            }
        }
        if (channel == Channel.DM) {
            String[] parts = source.split(" ");
            recipient = parts[parts.length - 1] + " ";
        }
        if (target == null) {
            String[] leftOfColon = source.split(" ");
            target = leftOfColon[leftOfColon.length - 1];
            if (target.startsWith("[")) {
                target = leftOfColon[leftOfColon.length - 2];
            }
        }

        Matcher match = levelKeywordPattern.matcher(keyword);
        if (match.matches()) {
            switch (match.group(1)) {
                case "ca":
                    classAverageCommand(channel, recipient, Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "c":
                    cataCommand(channel, recipient, Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "archer":
                case "arch":
                case "a":
                    classLevelCommand(channel, recipient, "arch", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "berserker":
                case "bers":
                case "b":
                    classLevelCommand(channel, recipient, "bers", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "healer":
                case "heal":
                case "h":
                    classLevelCommand(channel, recipient, "heal", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "m":
                    if (Integer.parseInt(match.group(2)) <= 7) {
                        return;
                    }
                case "mage":
                    classLevelCommand(channel, recipient, "mage", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "t":
                    if (Integer.parseInt(match.group(2)) <= 5) {
                        return;
                    }
                case "tank":
                    classLevelCommand(channel, recipient, "tank", Integer.parseInt(match.group(2)), target, flags);
                    break;
            }
        }

        switch (keyword) {
            case "kung":
                if (KungConfig.commandSettingKung.isActivated()
                        && KungConfig.commandSettingKung.isChannelEnabled(channel)) {
                    kungVersionCommand(channel, recipient);
                }
                break;
            case "yotp":
                if (KungConfig.groupSettingYearlyEvents.isActivated()
                        && KungConfig.commandSettingYOTP.isActivated()
                        && KungConfig.commandSettingYOTP.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.YOTP);
                }
                break;
            case "yotw":
                if (KungConfig.groupSettingYearlyEvents.isActivated()
                        && KungConfig.commandSettingYOTW.isActivated()
                        && KungConfig.commandSettingYOTW.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.YOTW);
                }
                break;
            case "yots":
                if (KungConfig.groupSettingYearlyEvents.isActivated()
                        && KungConfig.commandSettingYOTS.isActivated()
                        && KungConfig.commandSettingYOTS.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.YOTS);
                }
                break;
            case "jerry":
                if (KungConfig.groupSettingSpecialMayors.isActivated()
                        && KungConfig.commandSettingJerry.isActivated()
                        && KungConfig.commandSettingJerry.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.JERRY);
                }
                break;
            case "derpy":
                if (KungConfig.groupSettingSpecialMayors.isActivated()
                        && KungConfig.commandSettingDerpy.isActivated()
                        && KungConfig.commandSettingDerpy.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.DERPY);
                }
                break;
            case "scorp":
                if (KungConfig.groupSettingSpecialMayors.isActivated()
                        && KungConfig.commandSettingScorp.isActivated()
                        && KungConfig.commandSettingScorp.isChannelEnabled(channel)) {
                    specialEventCommand(channel, recipient, SpecialEvent.SCORP);
                }
                break;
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

    public void kungVersionCommand(Channel channel, String recipient) {
        String response = "";
        String modVersion = FabricLoader.getInstance()
                .getModContainer("kung")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        response += "v" + modVersion + " | Currently under development, not publicly accessible";
        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void specialEventCommand(Channel channel, String recipient, SpecialEvent specialEvent) {
        String response = "";
        int lastYear = Time.getCurrentYear() - 1;
        int yearsUntil = Math.floorMod(
                specialEvent.moduloRest - (lastYear % specialEvent.moduloValue), specialEvent.moduloValue);
        if (yearsUntil == 0 && Time.getCurrentDayOfYear() >= specialEvent.startingDay) {
            yearsUntil = specialEvent.moduloValue;
        }
        int targetYear = lastYear + yearsUntil;
        Instant startOfTargetYear =
                Time.getInstantFromYear(targetYear).plus(Time.SKYBLOCK_DAY.multipliedBy(specialEvent.startingDay - 1));
        Instant endOfTargetYear = startOfTargetYear.plus(Time.SKYBLOCK_YEAR);
        if (Instant.now().isAfter(startOfTargetYear)) {
            response += specialEvent.name + " is active right now. " + Time.getTimeUntil(endOfTargetYear) + " left!";
        } else {
            response += specialEvent.name + " is not active. Starts in " + Time.getTimeUntil(startOfTargetYear) + ".";
        }
        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void classAverageCommand(Channel channel, String recipient, int level, String target, String[] args) {
        String response = "";
        if (target == null) {
            target = Minecraft.getInstance().player.getName().getString();
        }
        String UUID = ProfileData.getUUID(target);
        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void cataCommand(Channel channel, String recipient, int level, String target, String[] args) {
        String response = "";
        if (target != null) {}

        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void classLevelCommand(
            Channel channel, String recipient, String className, int level, String target, String[] args) {
        String response = "";
        if (target != null) {}

        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void bestiaryCommand(Channel channel, String recipient, String target, String[] args) {
        String response = "";
        if (target != null) {}

        KungChatter.sendMessageInChannel(response, channel, recipient);
    }
}
