package beng.kung.client.features.chatCommands;

import beng.kung.client.KungChatter;
import beng.kung.client.KungClient;
import beng.kung.client.config.Channel;
import beng.kung.client.config.KungConfig;
import beng.kung.client.player.ProfileData;
import com.google.gson.JsonObject;
import java.time.Instant;
import java.util.*;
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
                                KungClient.EXECUTOR.execute(() -> {
                                    executeCommand(cmd, source, channel);
                                });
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
        // command: ca50 araqz -m6 -tomato
        String[] commandAndArguments = command.trim().split("\\s+", 2);
        // commandAndArguments: {ca50, araqz -m6 -tomato}
        String keyword = commandAndArguments[0].toLowerCase(Locale.ROOT);
        // keyword: ca50
        Pattern levelKeywordPattern = Pattern.compile("^([a-z]+)(\\d+)$");
        String target = null;
        Map<String, String> flags = new HashMap<>();

        if (commandAndArguments.length > 1) {
            String[] flagArray = commandAndArguments[1].split("\\s+-");
            // flagArray: {araqz, m6, tomato}
            if (!commandAndArguments[1].startsWith("-")) {
                target = flagArray[0];
                flagArray = Arrays.copyOfRange(flagArray, 1, flagArray.length);
            } else {
                flagArray[0] = flagArray[0].replaceFirst("-", "");
            }
            flags = extractValidFlags(flagArray);
            String[] leftOfColon = source.split(" ");
            String sender = leftOfColon[leftOfColon.length - 1];
            if (sender.startsWith("[")) {
                flags.putIfAbsent("player_name", leftOfColon[leftOfColon.length - 2]);
            } else {
                flags.putIfAbsent("player_name", sender);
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
        if (match.matches()
                && KungConfig.commandSettingCata.isActivated()
                && KungConfig.commandSettingCata.isChannelEnabled(channel)) {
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
                    classLevelCommand(channel, recipient, "archer", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "berserk":
                case "bers":
                case "b":
                    classLevelCommand(channel, recipient, "berserk", Integer.parseInt(match.group(2)), target, flags);
                    break;
                case "healer":
                case "heal":
                case "h":
                    classLevelCommand(channel, recipient, "healer", Integer.parseInt(match.group(2)), target, flags);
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
                    // specialEventCommand(channel, recipient, SpecialEvent.SCORP);
                    // SCORPIUS IS NO LONGER A CANDIDATE
                    KungChatter.sendMessageInChannel(
                            "Scorpius is no longer a special mayor candidate!", channel, recipient);
                }
                break;
            case "be":
            case "bestiary":
                if (KungConfig.commandSettingBestiary.isActivated()
                        && KungConfig.commandSettingBestiary.isChannelEnabled(channel)) {
                    bestiaryCommand(channel, recipient, target, flags);
                }
        }
    }

    private Map<String, String> extractValidFlags(String[] flagArray) {
        Map<String, String> flags = new java.util.HashMap<>(Map.of());
        for (String flag : flagArray) {
            flag = flag.toLowerCase(Locale.ROOT);
            if (flag.matches("f[1-7]|m[1-7]")) {
                flags.put("floor", flag);
            } else if (flag.equals("e") || flag.equals("entrance") || flag.equals("f0")) {
                flags.put("floor", "f0");
            } else if (ProfileData.PROFILE_NAMES.contains(flag)) {
                flags.put("profile", flag);
            } else if (Set.of("arch", "a", "archer").contains(flag)) {
                flags.put("single_class", "archer");
            } else if (Set.of("bers", "b", "berserk").contains(flag)) {
                flags.put("single_class", "berserk");
            } else if (Set.of("mage", "m").contains(flag)) {
                flags.put("single_class", "mage");
            } else if (Set.of("tank", "t").contains(flag)) {
                flags.put("single_class", "tank");
            } else if (Set.of("heal", "h", "healer").contains(flag)) {
                flags.put("single_class", "healer");
            } else {
                flags.put("player_name", flag);
            }
        }
        return flags;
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

    public void classAverageCommand(
            Channel channel, String recipient, int level, String target, Map<String, String> flags) {
        String response = "";
        if (target == null) {
            target = Minecraft.getInstance().player.getName().getString();
        }
        String UUID = ProfileData.getUUID(target);
        if (UUID == null) {
            response += "Couldn't find player " + target;
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        JsonObject profile = ProfileData.getProfile(UUID, flags.getOrDefault("profile", ""));
        if (profile == null) {
            response += target + " has no profile with that name";
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        String floor = flags.getOrDefault("floor", "m7");
        double archRuns = ProfileData.runsNeededForClassLevel(profile, "archer", level, floor);
        double bersRuns = ProfileData.runsNeededForClassLevel(profile, "berserk", level, floor);
        double mageRuns = ProfileData.runsNeededForClassLevel(profile, "mage", level, floor);
        double tankRuns = ProfileData.runsNeededForClassLevel(profile, "tank", level, floor);
        double healRuns = ProfileData.runsNeededForClassLevel(profile, "healer", level, floor);
        double[] runs = {archRuns, bersRuns, mageRuns, tankRuns, healRuns};
        Arrays.sort(runs);
        int k = 0;
        double summedRuns = 0;

        String onlyClass = flags.getOrDefault("single_class", null);
        if (onlyClass == null) {
            for (double d : runs) {
                if (d > 0) k++;
                summedRuns += d;
            }
            for (double d : runs) {
                if (4 * d < (4 * summedRuns / (3 + k)) && d > 0) {
                    summedRuns -= d;
                    k--;
                }
            }
            archRuns = Math.ceil(Math.max(0, (4 * archRuns - (4 * summedRuns / (3 + k)))) / 3);
            bersRuns = Math.ceil(Math.max(0, (4 * bersRuns - (4 * summedRuns / (3 + k)))) / 3);
            mageRuns = Math.ceil(Math.max(0, (4 * mageRuns - (4 * summedRuns / (3 + k)))) / 3);
            tankRuns = Math.ceil(Math.max(0, (4 * tankRuns - (4 * summedRuns / (3 + k)))) / 3);
            healRuns = Math.ceil(Math.max(0, (4 * healRuns - (4 * summedRuns / (3 + k)))) / 3);
            summedRuns = archRuns + bersRuns + mageRuns + tankRuns + healRuns;

            response += target + " needs " + (int) summedRuns + " " + floor + " runs for ca" + level + " ("
                    + (int) archRuns + " A | " + (int) bersRuns + " B | "
                    + (int) mageRuns + " M | " + (int) tankRuns + " T | "
                    + (int) healRuns + " H)";
        } else {
            double runsTotal = 0;
            switch (onlyClass) {
                case "archer":
                    runsTotal = Math.max(
                            archRuns, Math.max(Math.max(bersRuns, mageRuns), Math.max(tankRuns, healRuns)) * 4);
                    response += "Archer";
                    break;
                case "berserk":
                    runsTotal = Math.max(
                            bersRuns, Math.max(Math.max(archRuns, mageRuns), Math.max(tankRuns, healRuns)) * 4);
                    response += "Berserk";
                    break;
                case "mage":
                    runsTotal = Math.max(
                            mageRuns, Math.max(Math.max(bersRuns, archRuns), Math.max(tankRuns, healRuns)) * 4);
                    response += "Mage";
                    break;
                case "tank":
                    runsTotal = Math.max(
                            tankRuns, Math.max(Math.max(bersRuns, mageRuns), Math.max(archRuns, healRuns)) * 4);
                    response += "Tank";
                    break;
                case "healer":
                    runsTotal = Math.max(
                            healRuns, Math.max(Math.max(bersRuns, mageRuns), Math.max(tankRuns, archRuns)) * 4);
                    response += "Healer";
                    break;
            }
            response = target + " needs " + (int) Math.ceil(runsTotal) + " " + floor + " with only " + response
                    + " for ca" + level;
        }

        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void cataCommand(Channel channel, String recipient, int level, String target, Map<String, String> flags) {
        String response = "";
        if (target == null) {
            target = Minecraft.getInstance().player.getName().getString();
        }
        String UUID = ProfileData.getUUID(target);
        if (UUID == null) {
            response += "Couldn't find player " + target;
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        JsonObject profile = ProfileData.getProfile(UUID, flags.getOrDefault("profile", ""));
        if (profile == null) {
            response += target + " has no profile with that name";
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        String floor = flags.getOrDefault("floor", "m7");
        double runs = ProfileData.runsNeededForClassLevel(profile, "catacombs", level, floor);
        response += target + " needs " + (int) Math.ceil(runs) + " " + floor + " runs for c" + level;
        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void classLevelCommand(
            Channel channel, String recipient, String className, int level, String target, Map<String, String> flags) {
        String response = "";
        if (target == null) {
            target = Minecraft.getInstance().player.getName().getString();
        }
        String UUID = ProfileData.getUUID(target);
        if (UUID == null) {
            response += "Couldn't find player " + target;
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        JsonObject profile = ProfileData.getProfile(UUID, flags.getOrDefault("profile", ""));
        if (profile == null) {
            response += target + " has no profile with that name";
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        String floor = flags.getOrDefault("floor", "m7");
        double runs = ProfileData.runsNeededForClassLevel(profile, className, level, floor);
        response += target + " needs " + runs + " " + floor + " runs for "
                + ((className.equals("archer"))
                        ? "Arch"
                        : (className.equals("berserk"))
                                ? "Bers"
                                : (className.equals("healer")) ? "Heal" : (className.equals("mage")) ? "Mage" : "Tank")
                + " " + level;
        KungChatter.sendMessageInChannel(response, channel, recipient);
    }

    public void bestiaryCommand(Channel channel, String recipient, String target, Map<String, String> flags) {
        String response = "";
        String UUID = ProfileData.getUUID(flags.get("player_name"));
        if (UUID == null) {
            response += "Couldn't find player " + flags.get("player_name");
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        JsonObject profile = ProfileData.getProfile(UUID, flags.getOrDefault("profile", ""));
        if (profile == null) {
            response += flags.get("player_name") + " has no profile with that name";
            KungChatter.sendMessageInChannel(response, channel, recipient);
            return;
        }
        if (target != null) {
            response += flags.get("player_name") + ProfileData.getBestiaryProgress(profile, target);
        }

        KungChatter.sendMessageInChannel(response, channel, recipient);
    }
}
