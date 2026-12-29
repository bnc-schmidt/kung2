package beng.kung.client.mixins;

import beng.kung.client.config.KungConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InputConstants.class)
public class InputConstantsMixin {
    @WrapWithCondition(
            method = "releaseMouse",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLMouse;SDL_WarpMouseInWindow(JFF)V"))
    private static boolean dontCenterWhenTabbingOut(long l, float x, float y, Window window) {
        if (KungConfig.DONT_SNAP_MOUSE_ON_TAB_OUT.isActivated()) {
            return window.isFocused();
        }
        return true;
    }
}
