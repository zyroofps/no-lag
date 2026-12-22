package com.farmlag;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FarmLagScreen extends Screen {
    private static final int[] STEPS = {0, 16, 24, 32, 48, 64};
    private int slot;

    public FarmLagScreen() {
        super(Component.literal("Farm Lag Reducer"));
    }

    @Override
    protected void init() {
        slot = 0;
        toggle("Merge items", () -> Config.mergeItems, () -> Config.mergeItems = !Config.mergeItems);
        toggle("No redstone dust", () -> Config.noRedstoneParticles,
                () -> Config.noRedstoneParticles = !Config.noRedstoneParticles);
        toggle("No particles", () -> Config.noParticles, () -> Config.noParticles = !Config.noParticles);
        toggle("No rain", () -> Config.noRain, () -> Config.noRain = !Config.noRain);
        distance("Items", () -> Config.itemDistance, v -> Config.itemDistance = v);
        distance("Mobs", () -> Config.mobDistance, v -> Config.mobDistance = v);
        distance("XP orbs", () -> Config.orbDistance, v -> Config.orbDistance = v);
        cycle("Piston limit", new int[] {0, 32, 64, 128, 256}, "Off", "/tick",
                () -> Config.pistonLimit, v -> Config.pistonLimit = v);
        distance("Other entities", () -> Config.otherDistance, v -> Config.otherDistance = v);
        toggle("Fullbright", () -> Config.fullbright, () -> Config.fullbright = !Config.fullbright);
        toggle("FPS and XYZ", () -> Config.hud, () -> Config.hud = !Config.hud);
        toggle("Toggle sprint", () -> minecraft.options.toggleSprint().get(), () -> {
            minecraft.options.toggleSprint().set(!minecraft.options.toggleSprint().get());
            minecraft.options.save();
        });
        button(() -> "Close", this::onClose);
    }

    private void toggle(String name, BooleanSupplier value, Runnable flip) {
        button(() -> name + ": " + (value.getAsBoolean() ? "ON" : "OFF"), flip);
    }

    private void distance(String name, IntSupplier value, IntConsumer set) {
        cycle(name, STEPS, "Vanilla", " blocks", value, set);
    }

    // Each click moves to the next step.
    private void cycle(String name, int[] steps, String zero, String unit, IntSupplier value, IntConsumer set) {
        button(() -> name + ": " + (value.getAsInt() == 0 ? zero : value.getAsInt() + unit), () -> {
            int next = 0;
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == value.getAsInt()) next = (i + 1) % steps.length;
            }
            set.accept(steps[next]);
        });
    }

    // Lays buttons out in two columns.
    private void button(Supplier<String> label, Runnable action) {
        int x = width / 2 - 155 + (slot % 2) * 160;
        int y = height / 6 + (slot / 2) * 24;
        slot++;
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            Config.save();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }
}
