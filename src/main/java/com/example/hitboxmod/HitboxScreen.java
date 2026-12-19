package com.example.hitboxmod;

import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public class HitboxScreen extends class_437 {

    public HitboxScreen() {
        super(class_2561.method_43470("Hitbox Menu"));
    }

    private class_2561 toggleHitboxText() {
        return class_2561.method_43470("Hitbox: " + (HitboxConfig.enabled ? "§aON" : "§cOFF"));
    }

    private class_2561 toggleTotemText() {
        return class_2561.method_43470("Auto Totem: " + (HitboxConfig.autoTotem ? "§aON" : "§cOFF"));
    }

    private class_2561 toggleKillAuraText() {
        return class_2561.method_43470("Kill Aura: " + (HitboxConfig.killAura ? "§aON" : "§cOFF"));
    }

    private class_2561 togglePlayersOnlyText() {
        return class_2561.method_43470("Target: " + (HitboxConfig.killAuraPlayersOnly ? "§ePlayers Only" : "§bAll Entities"));
    }

    @Override
    protected void method_25426() {
        int w = 210;
        int x = this.field_22789 / 2 - w / 2;
        int y = this.field_22790 / 2 - 100;
        int gap = 22;

        // ===== TOGGLES =====
        this.method_37063(class_4185.method_46430(toggleHitboxText(), btn -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            btn.method_25355(toggleHitboxText());
        }).method_46434(x, y, w, 20).method_46431());

        this.method_37063(class_4185.method_46430(toggleTotemText(), btn -> {
            HitboxConfig.autoTotem = !HitboxConfig.autoTotem;
            btn.method_25355(toggleTotemText());
        }).method_46434(x, y + gap, w, 20).method_46431());

        this.method_37063(class_4185.method_46430(toggleKillAuraText(), btn -> {
            HitboxConfig.killAura = !HitboxConfig.killAura;
            btn.method_25355(toggleKillAuraText());
        }).method_46434(x, y + gap * 2, w, 20).method_46431());

        this.method_37063(class_4185.method_46430(togglePlayersOnlyText(), btn -> {
            HitboxConfig.killAuraPlayersOnly = !HitboxConfig.killAuraPlayersOnly;
            btn.method_25355(togglePlayersOnlyText());
        }).method_46434(x, y + gap * 3, w, 20).method_46431());

        // ===== SLIDERS =====
        int sliderY = y + gap * 4 + 10;

        // Hitbox Size
        this.method_37063(new class_357(x, sliderY, w, 20, class_2561.method_43473(),
                HitboxConfig.extra / HitboxConfig.MAX_EXTRA) {
            {
                method_25346();
            }

            @Override
            protected void method_25346() {
                method_25355(class_2561.method_43470("Hitbox Size: +" + String.format("%.2f", this.field_22753 * HitboxConfig.MAX_EXTRA)));
            }

            @Override
            protected void method_25344() {
                HitboxConfig.extra = (float) (this.field_22753 * HitboxConfig.MAX_EXTRA);
            }
        });

        // Reach
        float range = HitboxConfig.MAX_REACH - HitboxConfig.MIN_REACH;
        this.method_37063(new class_357(x, sliderY + gap, w, 20, class_2561.method_43473(),
                (HitboxConfig.reach - HitboxConfig.MIN_REACH) / range) {
            {
                method_25346();
            }

            @Override
            protected void method_25346() {
                float r = HitboxConfig.MIN_REACH + (float) this.field_22753 * range;
                method_25355(class_2561.method_43470("Reach: " + String.format("%.1f", r) + " block"));
            }

            @Override
            protected void method_25344() {
                HitboxConfig.reach = HitboxConfig.MIN_REACH + (float) this.field_22753 * range;
            }
        });

        // ===== DONE =====
        this.method_37063(class_4185.method_46430(class_2561.method_43470("§l§aDone"), btn -> this.method_25419())
                .method_46434(x, sliderY + gap * 2 + 12, w, 22).method_46431());
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        super.method_25394(context, mouseX, mouseY, delta);

        int cx = this.field_22789 / 2;
        int top = this.field_22790 / 2 - 122;

        // Title
        context.method_27534(this.field_22793, this.field_22785, cx, top, 0xFFFFFF);

        // Section labels
        context.method_25303(this.field_22793, "§7Toggles", cx - 100, top + 16, 0xAAAAAA);
        context.method_25303(this.field_22793, "§7Settings", cx - 100, top + 16 + 22 * 4 + 8, 0xAAAAAA);
    }
}
