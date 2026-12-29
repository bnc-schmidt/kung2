package beng.kung.client.features.util.kungCommands;

import beng.kung.client.ui.HudEditor;
import beng.kung.client.ui.KungMenu;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class KungCommands {
    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            dispatcher.register(ClientCommands.literal("kung")
                    .executes(KungCommands::kung)
                    .then(ClientCommands.literal("hud").executes(KungCommands::hudEditor))
                    .then(ClientCommands.literal("gui").executes(KungCommands::hudEditor))
                    .then(ClientCommands.literal("edit").executes(KungCommands::hudEditor)));
        });
    }

    private static int kung(CommandContext<FabricClientCommandSource> context) {
        KungMenu.open();
        return Command.SINGLE_SUCCESS;
    }

    private static int hudEditor(CommandContext<FabricClientCommandSource> context) {
        HudEditor.open();
        return Command.SINGLE_SUCCESS;
    }
}
