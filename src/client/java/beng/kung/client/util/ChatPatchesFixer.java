package beng.kung.client.util;

import net.fabricmc.loader.api.FabricLoader;
import obro1961.chatpatches.ChatPatches;

public class ChatPatchesFixer {

    public static int getChatHeightFixed(int originalHeight) {
        if (FabricLoader.getInstance().isModLoaded("chatpatches")) {
            return originalHeight - ChatPatches.config.calcDynamicChatShift();
        }
        return originalHeight;
    }
}
