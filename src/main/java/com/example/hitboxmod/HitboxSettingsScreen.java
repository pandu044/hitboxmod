package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class HitboxSettingsScreen extends Screen {
    private final Screen parent;

    public HitboxSettingsScreen(Screen parent) {
        super(Text.literal("Hitbox Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 50;
        int w = 200;

        this.addDrawableChild(new SliderWidget(cx - w / 2, top, w, 20,
                Text.literal("Range: " + String.format("%.1f", HitboxConfig.reach)),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / (HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH)
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Range: " + String.format("%.1f", HitboxConfig.reach)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH
                        + this.value * (HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH);
                HitboxConfig.reach = Math.round(HitboxConfig.reach * 10.0) / 10.0;
            }
        });

        this.addDrawableChild(new SliderWidget(cx - w / 2, top + 28, w, 20,
                Text.literal("Hitbox: " + String.format("%.1f", HitboxConfig.extra)),
                HitboxConfig.extra / HitboxConfig.MAX_EXTRA
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Hitbox: " + String.format("%.1f", HitboxConfig.extra)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.extra = this.value * HitboxConfig.MAX_EXTRA;
                HitboxConfig.extra = Math.round(HitboxConfig.extra * 10.0) / 10.0;
            }
        });

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.client.setScreen(parent))
                .dimensions(cx - 50, top + 70, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 50;
        context.fill(cx - 120, top - 30, cx + 120, top + 100, 0xE0101018);
        context.drawCenteredTextWithShadow(this.textRenderer, "§6§lHitbox Settings", cx, top - 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
