package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class HitboxScreen extends Screen {

    public HitboxScreen() {
        super(Text.literal("Hitbox Mod"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 110;

        int leftX = cx - 160;
        int rightX = cx + 10;
        int btnW = 150;
        int btnH = 20;
        int gap = 24;

        // ===== PVP COLUMN =====
        int y = top + 28;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Hitbox", HitboxConfig.enabled)),
                b -> {
                    HitboxConfig.enabled = !HitboxConfig.enabled;
                    b.setMessage(Text.literal(onOff("Hitbox", HitboxConfig.enabled)));
                }
        ).dimensions(leftX, y, btnW, btnH).build());
        y += gap;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Kill Aura", HitboxConfig.killAura)),
                b -> {
                    HitboxConfig.killAura = !HitboxConfig.killAura;
                    b.setMessage(Text.literal(onOff("Kill Aura", HitboxConfig.killAura)));
                }
        ).dimensions(leftX, y, btnW, btnH).build());
        y += gap;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Target Players", HitboxConfig.killAuraPlayersOnly)),
                b -> {
                    HitboxConfig.killAuraPlayersOnly = !HitboxConfig.killAuraPlayersOnly;
                    b.setMessage(Text.literal(onOff("Target Players", HitboxConfig.killAuraPlayersOnly)));
                }
        ).dimensions(leftX, y, btnW, btnH).build());
        y += gap + 8;

        // Range slider
        this.addDrawableChild(new SliderWidget(leftX, y, btnW, btnH,
                Text.literal("Range: " + String.format("%.1f", HitboxConfig.reach)),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / (HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH)
        ) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Range: " + String.format("%.1f", HitboxConfig.reach)));
            }

            @Override
            protected void applyValue() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + this.value * (HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH);
                HitboxConfig.reach = Math.round(HitboxConfig.reach * 10.0) / 10.0;
            }
        });
        y += gap;

        // Hitbox size slider
        this.addDrawableChild(new SliderWidget(leftX, y, btnW, btnH,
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

        // ===== PLAYER COLUMN =====
        y = top + 28;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Auto Totem", HitboxConfig.autoTotem)),
                b -> {
                    HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
                    b.setMessage(Text.literal(onOff("Auto Totem", HitboxConfig.autoTotem)));
                }
        ).dimensions(rightX, y, btnW, btnH).build());
        y += gap;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Auto Mace", HitboxConfig.autoMace)),
                b -> {
                    HitboxConfig.autoMace = !HitboxConfig.autoMace;
                    b.setMessage(Text.literal(onOff("Auto Mace", HitboxConfig.autoMace)));
                }
        ).dimensions(rightX, y, btnW, btnH).build());
        y += gap;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(onOff("Spear Boost", HitboxConfig.spearBoost)),
                b -> {
                    HitboxConfig.spearBoost = !HitboxConfig.spearBoost;
                    b.setMessage(Text.literal(onOff("Spear Boost", HitboxConfig.spearBoost)));
                }
        ).dimensions(rightX, y, btnW, btnH).build());
        y += gap + 8;

        // Mace switch distance slider
        this.addDrawableChild(new SliderWidget(rightX, y, btnW, btnH,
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

        // Close button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                b -> this.close()
        ).dimensions(cx - 50, top + 200, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = this.height / 2 - 110;

        // Dark panel background
        context.fill(cx - 175, top - 10, cx + 175, top + 230, 0xE0101018);
        // Border
        context.fill(cx - 175, top - 10, cx + 175, top - 9, 0xFF3A3A50);
        context.fill(cx - 175, top + 229, cx + 175, top + 230, 0xFF3A3A50);
        context.fill(cx - 175, top - 10, cx - 174, top + 230, 0xFF3A3A50);
        context.fill(cx + 174, top - 10, cx + 175, top + 230, 0xFF3A3A50);

        // Title
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lHITBOX MOD", cx, top, 0xFFFFFF);

        // Column headers
        context.drawTextWithShadow(this.textRenderer, "§6§lPVP", cx - 160, top + 14, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§b§lPLAYER", cx + 10, top + 14, 0xFFFFFF);

        // Divider line
        context.fill(cx - 1, top + 24, cx + 1, top + 190, 0xFF3A3A50);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String onOff(String name, boolean on) {
        return on ? "§a" + name + " §7[§aON§7]" : "§c" + name + " §7[§cOFF§7]";
    }
}
