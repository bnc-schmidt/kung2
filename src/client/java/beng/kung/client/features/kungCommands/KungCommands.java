package beng.kung.client.features.kungCommands;

import beng.kung.client.features.greenhousePlanner.GreenhousePlanner;
import beng.kung.client.features.kungMenu.KungMenu;
import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public class KungCommands {
    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            dispatcher.register(ClientCommands.literal("kung")
                    .executes(context -> {
                        KungMenu.open();
                        return Command.SINGLE_SUCCESS;
                    })
                    .then(ClientCommands.literal("greenhouse").executes(context -> {
                        GreenhousePlanner.open();
                        return Command.SINGLE_SUCCESS;
                    })));
        });
    }
}
