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
        int top = this.height / 2 - 40;

        this.addDrawableChild(new SliderWidget(
                cx - 100, top, 200, 20,
                Text.literal("Mace Dist: " + String.format("%.0f", HitboxConfig.maceDistance)),
                (HitboxConfig.maceDistance - 3.0) / 17.0
        ) {
            {
                setMessage(Text.literal("Mace Dist: " + String.format("%.0f", HitboxConfig.maceDistance)));
            }

            @Override
            protected void updateMessage() {
                HitboxConfig.maceDistance = 3.0 + this.value * 17.0;
                HitboxConfig.maceDistance = Math.round(HitboxConfig.maceDistance);
                setMessage(Text.literal("Mace Dist: " + String.format("%.0f", HitboxConfig.maceDistance)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.maceDistance = 3.0 + this.value * 17.0;
                HitboxConfig.maceDistance = Math.round(HitboxConfig.maceDistance);
            }
        });

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.client.setScreen(parent))
                .dimensions(cx - 50, top + 50, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = this.height / 2 - 40;

        context.fill(cx - 120, top - 30, cx + 120, top + 90, 0xE0101018);
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lMACE SETTINGS", cx, top - 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§7Jarak maksimal auto mace (saat lompat)", cx, top + 30, 0xAAAAAA);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
