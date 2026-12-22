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

    private Text onOff(String name, boolean value) {
        return Text.literal(name + ": " + (value ? "§aON" : "§cOFF"));
    }

    @Override
    protected void init() {
        int btnW = 140;
        int gap = 22;
        int colGap = 20;

        int leftX = this.width / 2 - btnW - colGap / 2;
        int rightX = this.width / 2 + colGap / 2;
        int startY = this.height / 2 - 100;

        // ===== KOLOM KIRI: PVP =====
        this.addDrawableChild(ButtonWidget.builder(
                onOff("Hitbox", HitboxConfig.enabled), btn -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            btn.setMessage(onOff("Hitbox", HitboxConfig.enabled));
        }).dimensions(leftX, startY, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                onOff("Kill Aura", HitboxConfig.killAura), btn -> {
            HitboxConfig.killAura = !HitboxConfig.killAura;
            btn.setMessage(onOff("Kill Aura", HitboxConfig.killAura));
        }).dimensions(leftX, startY + gap, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Target: " + (HitboxConfig.killAuraPlayersOnly ? "§ePlayers" : "§bAll")),
                btn -> {
                    HitboxConfig.killAuraPlayersOnly = !HitboxConfig.killAuraPlayersOnly;
                    btn.setMessage(Text.literal("Target: " + (HitboxConfig.killAuraPlayersOnly ? "§ePlayers" : "§bAll")));
                }).dimensions(leftX, startY + gap * 2, btnW, 20).build());

        // ===== KOLOM KANAN: PLAYER =====
        this.addDrawableChild(ButtonWidget.builder(
                onOff("Auto Totem", HitboxConfig.autoTotem), btn -> {
            HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
            btn.setMessage(onOff("Auto Totem", HitboxConfig.autoTotem));
        }).dimensions(rightX, startY, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                onOff("Auto Mace", HitboxConfig.autoMace), btn -> {
            HitboxConfig.autoMace = !HitboxConfig.autoMace;
            btn.setMessage(onOff("Auto Mace", HitboxConfig.autoMace));
        }).dimensions(rightX, startY + gap, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                onOff("Spear Boost", HitboxConfig.spearBoost), btn -> {
            HitboxConfig.spearBoost = !HitboxConfig.spearBoost;
            btn.setMessage(onOff("Spear Boost", HitboxConfig.spearBoost));
        }).dimensions(rightX, startY + gap * 2, btnW, 20).build());

        // ===== SLIDERS =====
        int sliderW = btnW * 2 + colGap;
        int sliderX = leftX;
        int sliderY = startY + gap * 3 + 12;

        float range = HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH;
        this.addDrawableChild(new SliderWidget(sliderX, sliderY, sliderW, 20, Text.empty(),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / range) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float r = HitboxConfig.MIN_REACH + (float) this.value * range;
                setMessage(Text.literal("Range: " + String.format("%.1f", r) + " block"));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + (float) this.value * range;
            }
        });

        this.addDrawableChild(new SliderWidget(sliderX, sliderY + gap, sliderW, 20, Text.empty(),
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

        this.addDrawableChild(new SliderWidget(sliderX, sliderY + gap * 2, sliderW, 20, Text.empty(),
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

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§l§aDone"), btn -> this.close())
                .dimensions(sliderX, sliderY + gap * 3 + 10, sliderW, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = this.height / 2 - 128;

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, top, 0xFFFFFF);

        int leftX = this.width / 2 - 140 - 10;
        int rightX = this.width / 2 + 10;

        context.drawTextWithShadow(this.textRenderer, Text.literal("§6§lPVP"), leftX + 50, top + 16, 0xFFAA00);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§b§lPLAYER"), rightX + 40, top + 16, 0x55FFFF);
    }
}
