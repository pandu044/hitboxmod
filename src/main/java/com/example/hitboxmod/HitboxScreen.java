package com.example.hitboxmod;

import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class HitboxScreen extends class_437 {

    private enum Tab { COMBAT, RENDER, PLAYER }

    private final List<ModuleEntry> modules = new ArrayList<>();

    public HitboxScreen() {
        super(class_2561.method_43470("Modules"));
    }

    @Override
    protected void method_25426() {
        modules.clear();

        // COMBAT
        modules.add(new ModuleEntry(Tab.COMBAT, "KillAura",
                () -> HitboxConfig.killAura, v -> HitboxConfig.killAura = v,
                () -> field_22787.method_1507(new KillAuraSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Hitbox",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> field_22787.method_1507(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Reach",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> field_22787.method_1507(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "SpearBoost",
                () -> HitboxConfig.spearBoost, v -> HitboxConfig.spearBoost = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "AutoMace",
                () -> HitboxConfig.autoMace, v -> HitboxConfig.autoMace = v,
                () -> field_22787.method_1507(new MaceSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "TriggerBot",
                () -> HitboxConfig.triggerBot, v -> HitboxConfig.triggerBot = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "Criticals",
                () -> HitboxConfig.criticals, v -> HitboxConfig.criticals = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "Velocity",
                () -> HitboxConfig.velocity, v -> HitboxConfig.velocity = v, null));

        // RENDER
        modules.add(new ModuleEntry(Tab.RENDER, "ESP Block",
                () -> HitboxConfig.espBlock, v -> HitboxConfig.espBlock = v,
                () -> field_22787.method_1507(new EspBlockSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.RENDER, "Player ESP",
                () -> HitboxConfig.playerEsp, v -> HitboxConfig.playerEsp = v, null));
        modules.add(new ModuleEntry(Tab.RENDER, "Fullbright",
                () -> HitboxConfig.fullbright, v -> HitboxConfig.fullbright = v, null));

        // PLAYER
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoTotem",
                () -> HitboxConfig.autoTotem, v -> HitboxConfig.autoTotem = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoSprint",
                () -> HitboxConfig.autoSprint, v -> HitboxConfig.autoSprint = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoEat",
                () -> HitboxConfig.autoEat, v -> HitboxConfig.autoEat = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoArmor",
                () -> HitboxConfig.autoArmor, v -> HitboxConfig.autoArmor = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "MidPearl",
                () -> HitboxConfig.middlePearl, v -> HitboxConfig.middlePearl = v, null));
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        context.method_25294(0, 0, this.field_22789, this.field_22790, 0x66000000);

        int panelW = 130;
        int panelH = 200;
        int gap = 8;
        int startX = this.field_22789 / 2 - (panelW * 3 + gap * 2) / 2;
        int startY = this.field_22790 / 2 - 120;

        String title = "Modules";
        int titleW = this.field_22793.method_1727(title);
        context.method_51433(this.field_22793, title, this.field_22789 / 2 - titleW / 2, startY - 18, 0xFFFFFFFF, true);

        drawCategory(context, mouseX, mouseY, startX, startY, panelW, panelH, Tab.COMBAT, "Combat");
        drawCategory(context, mouseX, mouseY, startX + panelW + gap, startY, panelW, panelH, Tab.RENDER, "Render");
        drawCategory(context, mouseX, mouseY, startX + (panelW + gap) * 2, startY, panelW, panelH, Tab.PLAYER, "Player");

        String hint = "Kiri = ON/OFF  |  Kanan = Setting";
        int hintW = this.field_22793.method_1727(hint);
        context.method_51433(this.field_22793, hint, this.field_22789 / 2 - hintW / 2, startY + panelH + 12, 0xFFAAAAAA, true);
    }

    private void drawCategory(class_332 context, int mouseX, int mouseY,
                              int x, int y, int w, int h, Tab tab, String title) {
        context.method_25294(x, y, x + w, y + 18, 0xFF4A4A55);
        context.method_25294(x, y + 18, x + w, y + h, 0xF0181820);
        context.method_25294(x, y, x + w, y + 1, 0xFF6A6A75);
        context.method_25294(x, y + h - 1, x + w, y + h, 0xFF3A3A50);
        context.method_25294(x, y, x + 1, y + h, 0xFF3A3A50);
        context.method_25294(x + w - 1, y, x + w, y + h, 0xFF3A3A50);

        int tw = this.field_22793.method_1727(title);
        context.method_51433(this.field_22793, title, x + (w - tw) / 2, y + 5, 0xFFFFFFFF, true);

        int row = 0;
        for (ModuleEntry m : modules) {
            if (m.tab != tab) continue;
            int ry = y + 24 + row * 16;
            boolean hovered = mouseX >= x + 3 && mouseX <= x + w - 3
                    && mouseY >= ry && mouseY <= ry + 14;
            if (hovered) {
                context.method_25294(x + 2, ry - 1, x + w - 2, ry + 14, 0x55FFFFFF);
            }

            boolean on = m.getter.getAsBoolean();
            context.method_25294(x + 7, ry + 4, x + 13, ry + 10, on ? 0xFF00FF55 : 0xFFFF3355);
            context.method_51433(this.field_22793, m.name, x + 18, ry + 3, on ? 0xFF55FF55 : 0xFFCCCCCC, true);
            row++;
        }
    }

    @Override
    public boolean method_25402(class_11909 click, boolean doubled) {
        double mouseX = click.method_74680();
        double mouseY = click.method_74681();
        int button = click.method_74682();

        int panelW = 130;
        int panelH = 200;
        int gap = 8;
        int startX = this.field_22789 / 2 - (panelW * 3 + gap * 2) / 2;
        int startY = this.field_22790 / 2 - 120;

        Tab[] tabs = { Tab.COMBAT, Tab.RENDER, Tab.PLAYER };
        for (int t = 0; t < 3; t++) {
            int x = startX + t * (panelW + gap);
            int y = startY;
            int row = 0;
            for (ModuleEntry m : modules) {
                if (m.tab != tabs[t]) continue;
                int ry = y + 24 + row * 16;
                if (mouseX >= x + 3 && mouseX <= x + panelW - 3
                        && mouseY >= ry && mouseY <= ry + 14) {
                    if (button == 0) {
                        m.setter.accept(!m.getter.getAsBoolean());
                        return true;
                    }
                    if (button == 1 && m.onSettings != null) {
                        m.onSettings.run();
                        return true;
                    }
                }
                row++;
            }
        }
        return super.method_25402(click, doubled);
    }

    @Override
    public boolean method_25422() {
        return false;
    }

    private static class ModuleEntry {
        final Tab tab;
        final String name;
        final BooleanSupplier getter;
        final Consumer<Boolean> setter;
        final Runnable onSettings;

        ModuleEntry(Tab tab, String name, BooleanSupplier getter, Consumer<Boolean> setter, Runnable onSettings) {
            this.tab = tab;
            this.name = name;
            this.getter = getter;
            this.setter = setter;
            this.onSettings = onSettings;
        }
    }
}
