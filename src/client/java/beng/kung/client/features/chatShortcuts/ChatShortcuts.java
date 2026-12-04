package beng.kung.client.features.chatShortcuts;

import beng.kung.Warp;
import beng.kung.client.config.KungConfig;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;

public class ChatShortcuts {
    Map<String, String> shortcuts = new HashMap<>();

    public ChatShortcuts() {
        fillHashmap();

        ClientCommandRegistrationCallback.EVENT.register(((dispatcher, buildContext) -> {
            for (Map.Entry<String, String> entry : shortcuts.entrySet()) {
                dispatcher.register(ClientCommands.literal(entry.getKey())
                        .requires(requirement -> KungConfig.featCommandShortcuts.isActivated())
                        .executes(context -> {
                            Minecraft.getInstance().player.connection.sendCommand(entry.getValue());
                            return Command.SINGLE_SUCCESS;
                        }));
            }
            dispatcher.register(ClientCommands.literal("cc")
                    .requires(requirement -> KungConfig.featCommandShortcuts.isActivated())
                    .executes(context -> {
                        Minecraft.getInstance().player.connection.sendCommand("chat coop");
                        return Command.SINGLE_SUCCESS;
                    })
                    .then(ClientCommands.argument("message", StringArgumentType.greedyString())
                            .executes(context -> {
                                Minecraft.getInstance()
                                        .player
                                        .connection
                                        .sendCommand("coopchat " + StringArgumentType.getString(context, "message"));
                                return Command.SINGLE_SUCCESS;
                            })));
        }));
    }

    private void fillHashmap() {
        for (Warp warp : Warp.values()) {
            String[] aliases = warp.getAliases();
            for (String alias : aliases) {
                shortcuts.put(alias, "warp " + aliases[0]);
            }
        }
        shortcuts.put("cp", "chat p");
        shortcuts.put("ca", "chat all");
        shortcuts.put("cg", "chat guild");
    }
}
