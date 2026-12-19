package de.fightpreset;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class PresetScreen extends Screen {
    private static final String[] ICONS = {
        "diamond_sword", "netherite_sword", "diamond_axe", "netherite_axe", "mace", "trident", "bow", "crossbow", "shield", "totem_of_undying",
        "end_crystal", "obsidian", "respawn_anchor", "glowstone", "golden_apple", "enchanted_golden_apple", "ender_pearl", "experience_bottle", "splash_potion", "cobweb",
        "netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots", "elytra", "firework_rocket", "tnt", "lava_bucket", "water_bucket", "arrow"
    };
    private static final int ROWS = 6;

    private record Drawn(int x, int y, ItemStack stack) {}

    private final Screen parent;
    private final List<Drawn> drawn = new ArrayList<>();
    private int selected = -1;
    private int scroll = 0;
    private String nameText = "";
    private String iconId = "minecraft:" + ICONS[0];
    private int iconGridX, iconGridY;

    public PresetScreen(Screen parent) {
        super(Text.literal("Fight Preset"));
        this.parent = parent;
        List<Preset> ps = PresetStore.data.presets;
        selected = PresetStore.data.active >= 0 ? PresetStore.data.active : (ps.isEmpty() ? -1 : 0);
        loadSelected();
    }

    private void loadSelected() {
        List<Preset> ps = PresetStore.data.presets;
        if (selected >= 0 && selected < ps.size()) {
            nameText = ps.get(selected).name;
            iconId = ps.get(selected).icon;
        }
    }

    private static String trim(String s) {
        return s.length() > 16 ? s.substring(0, 15) + "…" : s;
    }

    @Override
    protected void init() {
        drawn.clear();
        List<Preset> ps = PresetStore.data.presets;
        int left = width / 2 - 175;
        int top = 30;
        int rx = left + 160;

        // --- Liste links ---
        int maxScroll = Math.max(0, ps.size() - ROWS);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int r = 0; r < ROWS; r++) {
            int i = scroll + r;
            if (i >= ps.size()) break;
            final int idx = i;
            Preset p = ps.get(i);
            String label = (i == PresetStore.data.active ? "> " : "") + trim(p.name);
            Text t = Text.literal(label);
            if (i == selected) t = Text.literal(label).formatted(Formatting.YELLOW);
            addDrawableChild(ButtonWidget.builder(t, b -> {
                selected = idx;
                loadSelected();
                clearAndInit();
            }).dimensions(left, top + r * 22, 150, 20).build());
            Item it = PresetOverlay.itemOf(p.icon);
            if (it != null) drawn.add(new Drawn(left + 3, top + r * 22 + 2, new ItemStack(it)));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Hoch"), b -> { scroll--; clearAndInit(); })
            .dimensions(left, top + ROWS * 22 + 2, 73, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Runter"), b -> { scroll++; clearAndInit(); })
            .dimensions(left + 77, top + ROWS * 22 + 2, 73, 20).build());

        // --- Rechts: Name ---
        TextFieldWidget nameField = new TextFieldWidget(textRenderer, rx, top, 190, 20, Text.literal("Name"));
        nameField.setMaxLength(24);
        nameField.setPlaceholder(Text.literal("Preset-Name"));
        nameField.setText(nameText);
        nameField.setChangedListener(s -> nameText = s);
        addDrawableChild(nameField);

        // --- Rechts: Symbol-Auswahl ---
        iconGridX = rx;
        iconGridY = top + 38;
        for (int k = 0; k < ICONS.length; k++) {
            final String id = "minecraft:" + ICONS[k];
            int gx = iconGridX + (k % 10) * 19;
            int gy = iconGridY + (k / 10) * 19;
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> { iconId = id; clearAndInit(); })
                .dimensions(gx, gy, 18, 18).build());
            Item it = PresetOverlay.itemOf(id);
            if (it != null) drawn.add(new Drawn(gx + 1, gy + 1, new ItemStack(it)));
        }

        // --- Rechts: Aktionen ---
        int by = iconGridY + 3 * 19 + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Neu aus Inventar"), b -> createNew())
            .dimensions(rx, by, 93, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Inventar übernehmen"), b -> overwrite())
            .dimensions(rx + 97, by, 93, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Name & Symbol"), b -> rename())
            .dimensions(rx, by + 22, 93, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Aktiv an/aus"), b -> toggleActive())
            .dimensions(rx + 97, by + 22, 93, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Löschen").formatted(Formatting.RED), b -> delete())
            .dimensions(rx, by + 44, 190, 20).build());

        // --- Unten ---
        addDrawableChild(ButtonWidget.builder(
            Text.literal("Anzeige im Inventar: " + (PresetStore.data.enabled ? "AN" : "AUS")), b -> {
                PresetStore.data.enabled = !PresetStore.data.enabled;
                PresetStore.save();
                clearAndInit();
            }).dimensions(left, height - 28, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
            .dimensions(rx, height - 28, 190, 20).build());
    }

    private void createNew() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        List<Preset> ps = PresetStore.data.presets;
        String n = nameText == null || nameText.isBlank() ? "Preset " + (ps.size() + 1) : nameText.trim();
        ps.add(Preset.fromInventory(n, iconId, mc.player.getInventory()));
        selected = ps.size() - 1;
        if (PresetStore.data.active < 0) PresetStore.data.active = selected;
        scroll = Math.max(0, ps.size() - ROWS);
        PresetStore.save();
        clearAndInit();
    }

    private void overwrite() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<Preset> ps = PresetStore.data.presets;
        if (mc.player == null || selected < 0 || selected >= ps.size()) return;
        ps.get(selected).captureFrom(mc.player.getInventory());
        PresetStore.save();
    }

    private void rename() {
        List<Preset> ps = PresetStore.data.presets;
        if (selected < 0 || selected >= ps.size()) return;
        Preset p = ps.get(selected);
        if (nameText != null && !nameText.isBlank()) p.name = nameText.trim();
        p.icon = iconId;
        PresetStore.save();
        clearAndInit();
    }

    private void toggleActive() {
        if (selected < 0 || selected >= PresetStore.data.presets.size()) return;
        PresetStore.data.active = PresetStore.data.active == selected ? -1 : selected;
        PresetStore.save();
        clearAndInit();
    }

    private void delete() {
        List<Preset> ps = PresetStore.data.presets;
        if (selected < 0 || selected >= ps.size()) return;
        ps.remove(selected);
        if (PresetStore.data.active == selected) PresetStore.data.active = -1;
        else if (PresetStore.data.active > selected) PresetStore.data.active--;
        selected = Math.min(selected, ps.size() - 1);
        loadSelected();
        PresetStore.save();
        clearAndInit();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = width / 2 - 175;
        int rx = left + 160;
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Fight Preset"), width / 2, 10, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Symbol:"), rx, 30 + 26, 0xFFAAAAAA);

        for (Drawn d : drawn) ctx.drawItem(d.stack(), d.x(), d.y());

        // Rahmen um gewaehltes Symbol
        for (int k = 0; k < ICONS.length; k++) {
            if (iconId.equals("minecraft:" + ICONS[k])) {
                int gx = iconGridX + (k % 10) * 19;
                int gy = iconGridY + (k / 10) * 19;
                int c = 0xFFFFD000;
                ctx.fill(gx - 1, gy - 1, gx + 19, gy, c);
                ctx.fill(gx - 1, gy + 18, gx + 19, gy + 19, c);
                ctx.fill(gx - 1, gy, gx, gy + 18, c);
                ctx.fill(gx + 18, gy, gx + 19, gy + 18, c);
            }
        }

        if (PresetStore.data.presets.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, Text.literal("Leg dein Inventar an und klick"), left, 60, 0xFFAAAAAA);
            ctx.drawTextWithShadow(textRenderer, Text.literal("'Neu aus Inventar'."), left, 72, 0xFFAAAAAA);
        }
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
