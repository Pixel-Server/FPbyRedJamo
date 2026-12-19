package de.fightpreset;

import de.fightpreset.mixin.HandledScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class FightPresetClient implements ClientModInitializer {
    public static KeyBinding toggleKey;
    public static KeyBinding menuKey;

    private static Text toggleLabel() {
        return Text.literal("Preset: " + (PresetStore.data.enabled ? "AN" : "AUS"));
    }

    @Override
    public void onInitializeClient() {
        PresetStore.load();

        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("fightpreset", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.fightpreset.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, cat));
        menuKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.fightpreset.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, cat));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                PresetStore.data.enabled = !PresetStore.data.enabled;
                PresetStore.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Fight Preset: " + (PresetStore.data.enabled ? "AN" : "AUS")), true);
                }
            }
            while (menuKey.wasPressed()) {
                client.setScreen(new PresetScreen(client.currentScreen));
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen inv)) return;
            HandledScreenAccessor acc = (HandledScreenAccessor) inv;
            int ox = acc.fightpreset$getX();
            int oy = acc.fightpreset$getY();

            Screens.getButtons(screen).add(ButtonWidget.builder(toggleLabel(), b -> {
                PresetStore.data.enabled = !PresetStore.data.enabled;
                PresetStore.save();
                b.setMessage(toggleLabel());
            }).dimensions(ox, oy - 22, 70, 18).build());

            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Menü"), b ->
                client.setScreen(new PresetScreen(screen))
            ).dimensions(ox + 74, oy - 22, 44, 18).build());

            ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, tickDelta) ->
                PresetOverlay.render(inv, ctx));
        });
    }
}
