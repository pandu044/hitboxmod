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
        return Text.literal("Hitbox: " + (HitboxConfig.enabled ? "§aON" : "§cOFF"));
    }

    private Text toggleTotemText() {
        return Text.literal("Auto Totem: " + (HitboxConfig.autoTotem ? "§aON" : "§cOFF"));
    }

    private Text toggleKillAuraText() {
        return Text.literal("Kill Aura: " + (HitboxConfig.killAura ? "§aON" : "§cOFF"));
    }

    private Text togglePlayersOnlyText() {
        return Text.literal("Target: " + (HitboxConfig.killAuraPlayersOnly ? "§ePlayers Only" : "§bAll Entities"));
    }

    private Text toggleAutoMaceText() {
        return Text.literal("Auto Mace: " + (HitboxConfig.autoMace ? "§aON" : "§cOFF"));
    }

    @Override
    protected void init() {
        int w = 210;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 120;
        int gap = 22;

        // ===== TOGGLES =====
        this.addDrawableChild(ButtonWidget.builder(toggleHitboxText(), btn -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            btn.setMessage(toggleHitboxText());
        }).dimensions(x, y, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(toggleTotemText(), btn -> {
            HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
            btn.setMessage(toggleTotemText());
        }).dimensions(x, y + gap, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(toggleKillAuraText(), btn -> {
            HitboxConfig.killAura = !HitboxConfig.killAura;
            btn.setMessage(toggleKillAuraText());
        }).dimensions(x, y + gap * 2, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(togglePlayersOnlyText(), btn -> {
            HitboxConfig.killAuraPlayersOnly = !HitboxConfig.killAuraPlayersOnly;
            btn.setMessage(togglePlayersOnlyText());
        }).dimensions(x, y + gap * 3, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(toggleAutoMaceText(), btn -> {
            HitboxConfig.autoMace = !HitboxConfig.autoMace;
            btn.setMessage(toggleAutoMaceText());
        }).dimensions(x, y + gap * 4, w, 20).build());

        // ===== SLIDERS =====
        int sliderY = y + gap * 5 + 10;

        // Hitbox Size
        this.addDrawableChild(new SliderWidget(x, sliderY, w, 20, Text.empty(),
                HitboxConfig.extra / HitboxConfig.MAX_EXTRA) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Hitbox Size: +" + String.format("%.2f", this.value * HitboxConfig.MAX_EXTRA)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.extra = (float) (this.value * HitboxConfig.MAX_EXTRA);
            }
        });

        // Reach
        float range = HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH;
        this.addDrawableChild(new SliderWidget(x, sliderY + gap, w, 20, Text.empty(),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / range) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float r = HitboxConfig.MIN_REACH + (float) this.value * range;
                setMessage(Text.literal("Reach: " + String.format("%.1f", r) + " block"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + (float) this.value * range;
            }
        });

        // Mace Switch Distance (5 - 40 block)
        this.addDrawableChild(new SliderWidget(x, sliderY + gap * 2, w, 20, Text.empty(),
                (HitboxConfig.maceSwitchDistance - 5.0f) / 35.0f) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float d = 5.0f + (float) this.value * 35.0f;
                setMessage(Text.literal("Mace Switch: " + String.format("%.0f", d) + " block"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.maceSwitchDistance = 5.0f + (float) this.value * 35.0f;
            }
        });

        // ===== DONE =====
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§l§aDone"), btn -> this.close())
                .dimensions(x, sliderY + gap * 3 + 12, w, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = this.height / 2 - 142;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, top, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§7Toggles"), cx - 100, top + 16, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§7Settings"), cx - 100, top + 16 + 22 * 5 + 8, 0xAAAAAA);
    }
}
