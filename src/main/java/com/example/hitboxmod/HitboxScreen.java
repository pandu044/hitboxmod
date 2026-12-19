package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class HitboxScreen extends Screen {

    public HitboxScreen() {
        super(Text.literal("Hitbox Menu"));
    }

    private Text toggleText() {
        return Text.literal("Hitbox: " + (HitboxConfig.enabled ? "ON" : "OFF"));
    }

    private Text totemText() {
        return Text.literal("Auto Totem: " + (HitboxConfig.autoTotem ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 200, x = width / 2 - w / 2, y = height / 2 - 68;

        addDrawableChild(ButtonWidget.builder(toggleText(), b -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            b.setMessage(toggleText());
        }).dimensions(x, y, w, 20).build());

        addDrawableChild(new SliderWidget(x, y + 26, w, 20, Text.empty(),
                HitboxConfig.extra / HitboxConfig.MAX_EXTRA) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Ukuran hitbox: +" + String.format("%.2f", value * HitboxConfig.MAX_EXTRA)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.extra = (float) (value * HitboxConfig.MAX_EXTRA);
            }
        });

        float range = HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH;
        addDrawableChild(new SliderWidget(x, y + 52, w, 20, Text.empty(),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / range) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                float r = HitboxConfig.MIN_REACH + (float) value * range;
                setMessage(Text.literal("Jangkauan: " + String.format("%.1f", r) + " blok"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + (float) value * range;
            }
        });

        addDrawableChild(ButtonWidget.builder(totemText(), b -> {
            HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
            b.setMessage(totemText());
        }).dimensions(x, y + 78, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), b -> close())
                .dimensions(x, y + 104, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 90, 0xFFFFFFFF);
    }
}
