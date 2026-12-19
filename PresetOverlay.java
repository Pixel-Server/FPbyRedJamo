package de.fightpreset;

import de.fightpreset.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;

public final class PresetOverlay {
    private static final int GREEN = 0x5500DD00;
    private static final int YELLOW = 0x66FFD000;
    private static final int RED = 0x66FF2020;
    private static final int RED_EMPTY = 0x40FF2020;
    private static final int GHOST_FADE = 0xA08B8B8B; // Slot-Grau, laesst das Item "durchscheinen"

    private PresetOverlay() {}

    public static Item itemOf(String id) {
        Identifier ident = Identifier.tryParse(id);
        if (ident == null) return null;
        Item item = Registries.ITEM.get(ident);
        return item;
    }

    public static void render(InventoryScreen screen, DrawContext ctx) {
        if (!PresetStore.data.enabled) return;
        Preset p = PresetStore.active();
        if (p == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        HandledScreenAccessor acc = (HandledScreenAccessor) screen;
        int ox = acc.fightpreset$getX();
        int oy = acc.fightpreset$getY();
        PlayerInventory inv = mc.player.getInventory();

        for (Slot slot : screen.getScreenHandler().slots) {
            if (slot.inventory != inv) continue;
            int idx = slot.getIndex();
            if (idx < 0 || idx >= Preset.SLOTS) continue;

            String want = p.itemAt(idx);
            if (want.isEmpty()) continue;
            Item wantItem = itemOf(want);
            if (wantItem == null) continue;

            ItemStack have = slot.getStack();
            int x = ox + slot.x;
            int y = oy + slot.y;

            if (have.isEmpty()) {
                // Fehlt: Ghost-Item + leichtes Rot
                ctx.drawItem(new ItemStack(wantItem), x, y);
                ctx.fill(x, y, x + 16, y + 16, GHOST_FADE);
                ctx.fill(x, y, x + 16, y + 16, RED_EMPTY);
            } else if (have.isOf(wantItem)) {
                boolean enough = have.getCount() >= p.countAt(idx);
                ctx.fill(x, y, x + 16, y + 16, enough ? GREEN : YELLOW);
            } else {
                ctx.fill(x, y, x + 16, y + 16, RED);
            }
        }
    }
}
