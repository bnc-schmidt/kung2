package beng.kung.client.mixins;

import beng.kung.client.features.util.peekChat.PeekChat;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(at = @At("HEAD"), cancellable = true, method = "onScroll")
    private void onScroll(long handle, double xoffset, double yoffset, CallbackInfo ci) {
        if (PeekChat.isPeeking()) {
            PeekChat.scroll(yoffset);
            ci.cancel();
        }
    }
}
