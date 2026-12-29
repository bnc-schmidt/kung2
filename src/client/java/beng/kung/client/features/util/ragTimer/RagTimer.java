package beng.kung.client.features.util.ragTimer;

import beng.kung.client.ServerTicks;
import beng.kung.client.util.ItemHelper;
import beng.kung.client.util.TextHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

public class RagTimer {
    public static long lastRagClick = 0;
    public static long startCastTick = -401;
    public static final long DURATION_ACTIVE = 200;
    public static final long DURATION_COOLDOWN = 400;
    public static boolean cancelled = false;
    public static long cancelledTick = 0;

    public static void init() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack mainHandItem = player.getMainHandItem();
            String id = ItemHelper.getItemID(mainHandItem);
            if (id.equals("RAGNAROCK_AXE") && ServerTicks.getTicks() - startCastTick > DURATION_COOLDOWN) {
                lastRagClick = ServerTicks.getTicks();
            }
            return InteractionResult.PASS;
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (message.getString().contains("CASTING IN ")) {
                if (ServerTicks.getTicks() - lastRagClick < 20) {
                    startCastTick = lastRagClick;
                }
            } else if (TextHelper.cleanMessage((message).getString())
                    .equals("Ragnarock was cancelled due to taking damage!")) {
                cancelRag();
            }
        });
    }

    public static void cancelRag() {
        cancelled = true;
        startCastTick = lastRagClick;
        cancelledTick = ServerTicks.getTicks();
    }
}
