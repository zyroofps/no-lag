package com.farmlag;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class FarmLagClient implements ClientModInitializer {
    private Integer savedFov;

    @Override
    public void onInitializeClient() {
        KeyMapping open = key("key.farmlag.open", InputConstants.KEY_J);
        KeyMapping zoom = key("key.farmlag.zoom", InputConstants.KEY_C);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new FarmLagScreen());
            }
            zoom(client, zoom.isDown());
            if (client.player == null || client.level == null) return;
            fullbright(client);
            if (Config.noRain) {
                client.level.setRainLevel(0);
                client.level.setThunderLevel(0);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("farmlag", "info"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            if (!Config.hud || client.player == null) return;
            String text = "FPS " + client.getFps() + "  |  XYZ " + client.player.getBlockX()
                    + " " + client.player.getBlockY() + " " + client.player.getBlockZ();
            graphics.text(client.font, text, 4, 4, 0xFFFFFFFF, true);
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, code, KeyMapping.Category.MISC));
    }

    // Lowers FOV while the key is held, then restores the player's own value.
    private void zoom(Minecraft client, boolean held) {
        if (held && savedFov == null) {
            savedFov = client.options.fov().get();
            client.options.fov().set(30);
        } else if (!held && savedFov != null) {
            client.options.fov().set(savedFov);
            savedFov = null;
        }
    }

    // Uses a night vision effect that exists only on this client.
    private static void fullbright(Minecraft client) {
        MobEffectInstance current = client.player.getEffect(MobEffects.NIGHT_VISION);
        if (Config.fullbright && current == null) {
            client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                    MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        } else if (!Config.fullbright && current != null && current.isInfiniteDuration()) {
            client.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }
}
