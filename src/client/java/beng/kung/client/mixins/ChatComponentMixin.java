package beng.kung.client.mixins;

import beng.kung.client.features.peekChat.PeekChat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @ModifyExpressionValue(
            method = "getHeight",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;isChatFocused()Z"))
    private boolean isChatFocused(boolean original) {
        if (PeekChat.isPeeking()) {
            return true;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "addMessageToDisplayQueue",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;isChatFocused()Z"))
    private boolean addMessageToDisplayQueue(boolean original) {
        if (PeekChat.isPeeking()) {
            return true;
        }
        return original;
    }
}
