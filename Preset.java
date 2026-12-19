package de.fightpreset;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

public class Preset {
    public static final int SLOTS = 41; // 0-8 Hotbar, 9-35 Inventar, 36-39 Ruestung (Schuhe..Helm), 40 Offhand

    public String name = "Preset";
    public String icon = "minecraft:diamond_sword";
    public String[] items = new String[SLOTS];
    public int[] counts = new int[SLOTS];

    public static Preset fromInventory(String name, String icon, PlayerInventory inv) {
        Preset p = new Preset();
        p.name = name;
        p.icon = icon;
        p.captureFrom(inv);
        return p;
    }

    public void captureFrom(PlayerInventory inv) {
        sanitize();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = i < inv.size() ? inv.getStack(i) : ItemStack.EMPTY;
            if (s.isEmpty()) {
                items[i] = "";
                counts[i] = 0;
            } else {
                items[i] = Registries.ITEM.getId(s.getItem()).toString();
                counts[i] = s.getCount();
            }
        }
    }

    public String itemAt(int i) {
        if (items == null || i < 0 || i >= items.length || items[i] == null) return "";
        return items[i];
    }

    public int countAt(int i) {
        if (counts == null || i < 0 || i >= counts.length) return 1;
        return Math.max(1, counts[i]);
    }

    public void sanitize() {
        if (name == null) name = "Preset";
        if (icon == null) icon = "minecraft:diamond_sword";
        if (items == null || items.length != SLOTS) {
            String[] n = new String[SLOTS];
            if (items != null) System.arraycopy(items, 0, n, 0, Math.min(items.length, SLOTS));
            items = n;
        }
        if (counts == null || counts.length != SLOTS) {
            int[] n = new int[SLOTS];
            if (counts != null) System.arraycopy(counts, 0, n, 0, Math.min(counts.length, SLOTS));
            counts = n;
        }
    }
}
