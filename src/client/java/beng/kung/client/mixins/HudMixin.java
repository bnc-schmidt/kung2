package beng.kung.client.mixins;

import beng.kung.client.features.util.peekChat.PeekChat;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Hud.class)
public class HudMixin {
    @ModifyArg(
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/ChatComponent;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"),
            method = "extractChat",
            index = 5)
    private ChatComponent.DisplayMode extractChat(ChatComponent.DisplayMode displayMode) {
        if (PeekChat.isPeeking()) {
            return ChatComponent.DisplayMode.FOREGROUND;
        }
        return displayMode;
    }
}
