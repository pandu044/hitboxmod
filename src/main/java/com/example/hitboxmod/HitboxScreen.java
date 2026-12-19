package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class HitboxScreen extends Screen {
    private ButtonWidget toggle;

    public HitboxScreen() {
        super(Text.literal("Hitbox Menu"));
    }

    private Text toggleText() {
        return Text.literal("Hitbox: " + (HitboxConfig.enabled ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int w = 200, x = width / 2 - w / 2, y = height / 2 - 40;

        toggle = ButtonWidget.builder(toggleText(), b -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            b.setMessage(toggleText());
        }).dimensions(x, y, w, 20).build();
        addDrawableChild(toggle);

        addDrawableChild(new SliderWidget(x, y + 26, w, 20, Text.empty(),
                HitboxConfig.extra / HitboxConfig.MAX) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Ukuran: +" + String.format("%.2f", value * HitboxConfig.MAX) + " blok"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.extra = (float) (value * HitboxConfig.MAX);
            }
        });

        addDrawableChild(ButtonWidget.builder(Text.literal("Selesai"), b -> close())
                .dimensions(x, y + 52, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 62, 0xFFFFFFFF);
    }
}
