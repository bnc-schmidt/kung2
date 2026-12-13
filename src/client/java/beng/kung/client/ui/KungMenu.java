package beng.kung.client.ui;

import beng.kung.client.config.*;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class KungMenu extends KungScreen {
    private Set<Setting> openedSettings = new HashSet<>();
    private KeybindSetting waitingOnKeypress = null;

    public KungMenu(Component title) {
        super(title);
    }

    public static void open() {
        Minecraft.getInstance()
                .schedule(() -> Minecraft.getInstance().gui.setScreen(new KungMenu(Component.literal("Kung"))));
    }

    @Override
    protected void init() {
        List<Category> categories = KungConfig.getCategories();
        int xOffset = 6;
        for (Category cat : categories) {
            int yOffset = 18;
            // display title
            addRenderableWidget(new TitleRow(xOffset, yOffset, cat.getName()));
            yOffset += Theme.TITLE_HEIGHT;
            List<Feature> features = cat.getFeatures();
            for (Feature feat : features) {
                // display features and settings
                yOffset = addEntry(xOffset, yOffset, feat, -1);
            }
            xOffset += Theme.COLUMN_WIDTH + Theme.COLUMN_SPACING;
        }
    }

    private int addEntry(int x, int y, Setting entry, int depth) {
        addRenderableWidget(new MenuRow(
                x,
                y,
                entry,
                depth,
                openedSettings.contains(entry),
                () -> {
                    if (openedSettings.contains(entry)) {
                        openedSettings.remove(entry);
                    } else {
                        openedSettings.add(entry);
                    }
                    rebuildWidgets();
                },
                () -> {
                    if (entry instanceof KeybindSetting keybindSetting) {
                        waitingOnKeypress = keybindSetting;
                    }
                    rebuildWidgets();
                },
                waitingOnKeypress != null && entry == waitingOnKeypress));
        y += Theme.ENTRY_HEIGHT;
        if (openedSettings.contains(entry)) {
            List<Setting> subEntries = entry.getChildren();
            for (Setting subEntry : subEntries) {
                y = addEntry(x, y, subEntry, depth + 1);
            }
        }
        return y;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (waitingOnKeypress != null) {
            if (keyEvent.isEscape()) {
                waitingOnKeypress.changeKeybind(InputConstants.UNKNOWN);
            } else {
                waitingOnKeypress.changeKeybind(InputConstants.getKey(keyEvent));
            }
            waitingOnKeypress = null;
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public void removed() {
        super.removed();
        KungConfig.save();
        ClientCommands.refreshCommandCompletions();
    }
}
