package beng.kung.client.ui;

import beng.kung.client.config.KungConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class HudEditor extends KungScreen {
    protected HudEditor(Component title) {
        super(title);
    }

    public static void open() {
        Minecraft.getInstance()
                .schedule(() ->
                        Minecraft.getInstance().gui.setScreen(new HudEditor(Component.literal("Kung - HudEditor"))));
    }

    public void init() {
        for (KungHudElement khe : KungHudElementRegistry.getRegisteredHudElements()) {
            if (khe.isEnabled()) super.addRenderableWidget(new KungHudWidget(khe));
        }
    }

    @Override
    public void removed() {
        super.removed();
        KungConfig.save();
    }
}
