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

    private Text toggleHitboxText() {
        return Text.literal("Hitbox: " + (HitboxConfig.enabled ? "ON" : "OFF"));
    }

    private Text toggleTotemText() {
        return Text.literal("Auto Totem: " + (HitboxConfig.autoTotem ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 200;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 80;

        // Toggle Hitbox
        this.addDrawableChild(ButtonWidget.builder(toggleHitboxText(), btn -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            btn.setMessage(toggleHitboxText());
        }).dimensions(x, y, w, 20).build());

        // Toggle Auto Totem
        this.addDrawableChild(ButtonWidget.builder(toggleTotemText(), btn -> {
            HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
            btn.setMessage(toggleTotemText());
        }).dimensions(x, y + 26, w, 20).build());

        // Slider Ukuran Hitbox
        this.addDrawableChild(new SliderWidget(x, y + 52, w, 20, Text.empty(),
                HitboxConfig.extra / HitboxConfig.MAX_EXTRA) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Ukuran hitbox: +" + String.format("%.2f", this.value * HitboxConfig.MAX_EXTRA)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.extra = (float) (this.value * HitboxConfig.MAX_EXTRA);
            }
        });

        // Slider Jangkauan
        float range = HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH;
        this.addDrawableChild(new SliderWidget(x, y + 78, w, 20, Text.empty(),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / range) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float r = HitboxConfig.MIN_REACH + (float) this.value * range;
                setMessage(Text.literal("Jangkauan: " + String.format("%.1f", r) + " blok"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + (float) this.value * range;
            }
        });

        // Tombol Selesai
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), btn -> this.close())
                .dimensions(x, y + 110, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 100, 0xFFFFFF);
    }
}
