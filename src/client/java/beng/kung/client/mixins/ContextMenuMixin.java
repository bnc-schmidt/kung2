package beng.kung.client.mixins;

import beng.kung.client.features.util.chatChannels.ChatChannelTabs;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import obro1961.chatpatches.gui.ContextMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(ContextMenu.class)
public class ContextMenuMixin {
    @ModifyExpressionValue(
            method = "<init>",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/gui/components/ChatComponent;allMessages:Ljava/util/List;"))
    public List<GuiMessage> removeHiddenChatMessages(List<GuiMessage> allMessages) {
        List<GuiMessage> actualMessages = new ArrayList<>();
        for (GuiMessage gm : allMessages) {
            if (ChatChannelTabs.isMessageShown(gm)) {
                actualMessages.add(gm);
            }
        }
        return actualMessages;
    }
}
