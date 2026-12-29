package beng.kung.client.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public class ItemHelper {
    public static String getItemID(ItemStack item) {
        if (!item.isEmpty()) {
            CustomData customData = item.get(DataComponents.CUSTOM_DATA);
            if (customData != null) {
                return customData.copyTag().getStringOr("id", "");
            }
        }
        return "";
    }

    public static List<String> getFromLore(ItemStack item, String... targets) {
        List<String> results = new ArrayList<>();
        if (item == null) {
            return results;
        }
        ItemLore lore = item.get(DataComponents.LORE);
        if (lore == null) {
            return results;
        }
        List<Component> lines = lore.lines();
        for (Component line : lines) {
            for (String target : targets) {
                if (line.getString().trim().startsWith(target)) {
                    results.add(line.getString().trim().replace(target, ""));
                    break;
                }
            }
        }
        return results;
    }

    public static String getFromLore(ItemStack item, String target) {
        if (item == null) {
            return "";
        }
        ItemLore lore = item.get(DataComponents.LORE);
        if (lore == null) {
            return "";
        }
        List<Component> lines = lore.lines();
        for (Component line : lines) {
            if (line.getString().trim().startsWith(target)) {
                return line.getString().trim().replace(target, "");
            }
        }
        return "";
    }
}
