package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class EspBlockSettingsScreen extends Screen {
    private final Screen parent;

    public EspBlockSettingsScreen(Screen parent) {
        super(Text.literal("ESP Block Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 110;
        int w = 180;
        int gap = 22;
        int y = top;

        y = addToggle(cx, y, w, "Chest", () -> HitboxConfig.espChest, v -> HitboxConfig.espChest = v);
        y += gap;
        y = addToggle(cx, y, w, "Ender Chest", () -> HitboxConfig.espEnderChest, v -> HitboxConfig.espEnderChest = v);
        y += gap;
        y = addToggle(cx, y, w, "Spawner", () -> HitboxConfig.espSpawner, v -> HitboxConfig.espSpawner = v);
        y += gap;
        y = addToggle(cx, y, w, "Shulker", () -> HitboxConfig.espShulker, v -> HitboxConfig.espShulker = v);
        y += gap;
        y = addToggle(cx, y, w, "Hopper", () -> HitboxConfig.espHopper, v -> HitboxConfig.espHopper = v);
        y += gap;
        y = addToggle(cx, y, w, "Furnace", () -> HitboxConfig.espFurnace, v -> HitboxConfig.espFurnace = v);
        y += gap + 6;

        this.addDrawableChild(new SliderWidget(cx - w / 2, y, w, 20,
                Text.literal("Range: " + String.format("%.0f", HitboxConfig.espRange)),
                (HitboxConfig.espRange - 16.0) / (128.0 - 16.0)
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Range: " + String.format("%.0f", HitboxConfig.espRange)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.espRange = 16.0 + this.value * (128.0 - 16.0);
                HitboxConfig.espRange = Math.round(HitboxConfig.espRange);
            }
        });

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.client.setScreen(parent))
                .dimensions(cx - 50, y + 36, 100, 20).build());
    }

    private int addToggle(int cx, int y, int w, String name,
                          java.util.function.BooleanSupplier get,
                          java.util.function.Consumer<Boolean> set) {
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(get.getAsBoolean() ? "§a" + name + " §7[§aON§7]" : "§c" + name + " §7[§cOFF§7]"),
                b -> {
                    set.accept(!get.getAsBoolean());
                    b.setMessage(Text.literal(get.getAsBoolean()
                            ? "§a" + name + " §7[§aON§7]"
                            : "§c" + name + " §7[§cOFF§7]"));
                }
        ).dimensions(cx - w / 2, y, w, 20).build());
        return y;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 110;
        context.fill(cx - 110, top - 28, cx + 110, top + 220, 0xE0101018);
        context.drawCenteredTextWithShadow(this.textRenderer, "§e§lESP Block Settings", cx, top - 18, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
