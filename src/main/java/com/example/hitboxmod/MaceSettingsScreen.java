package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class MaceSettingsScreen extends Screen {
    private final Screen parent;

    public MaceSettingsScreen(Screen parent) {
        super(Text.literal("Mace Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 30;
        int w = 200;

        this.addDrawableChild(new SliderWidget(cx - w / 2, top, w, 20,
                Text.literal("Mace Dist: " + String.format("%.0f", HitboxConfig.maceSwitchDistance)),
                (HitboxConfig.maceSwitchDistance - 5.0) / 25.0
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Mace Dist: " + String.format("%.0f", HitboxConfig.maceSwitchDistance)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.maceSwitchDistance = 5.0 + this.value * 25.0;
                HitboxConfig.maceSwitchDistance = Math.round(HitboxConfig.maceSwitchDistance);
            }
        });

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.client.setScreen(parent))
                .dimensions(cx - 50, top + 40, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 30;
        context.fill(cx - 120, top - 30, cx + 120, top + 80, 0xE0101018);
        context.drawCenteredTextWithShadow(this.textRenderer, "§b§lAuto Mace Settings", cx, top - 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
