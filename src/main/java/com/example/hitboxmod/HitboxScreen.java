package com.example.hitboxmod;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class HitboxScreen extends Screen {

    private enum Tab { COMBAT, RENDER, MOVEMENT, PLAYER }

    private final List<ModuleEntry> modules = new ArrayList<>();

    public HitboxScreen() {
        super(Text.literal("Modules"));
    }

    @Override
    protected void init() {
        modules.clear();

        modules.add(new ModuleEntry(Tab.COMBAT, "KillAura",
                () -> HitboxConfig.killAura, v -> HitboxConfig.killAura = v,
                () -> client.setScreen(new KillAuraSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Hitbox",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Reach",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "SpearBoost",
                () -> HitboxConfig.spearBoost, v -> HitboxConfig.spearBoost = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "AutoMace",
                () -> HitboxConfig.autoMace, v -> HitboxConfig.autoMace = v,
                () -> client.setScreen(new MaceSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "TriggerBot",
                () -> HitboxConfig.triggerBot, v -> HitboxConfig.triggerBot = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "TriggerBot Settings")
                        .addSlider("Cooldown", 0.5, 1.0,
                                () -> HitboxConfig.triggerBotCooldown,
                                v -> HitboxConfig.triggerBotCooldown = v))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Criticals",
                () -> HitboxConfig.criticals, v -> HitboxConfig.criticals = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "Velocity",
                () -> HitboxConfig.velocity, v -> HitboxConfig.velocity = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Velocity Settings")
                        .addSlider("Factor", 0.0, 1.0,
                                () -> HitboxConfig.velocityFactor,
                                v -> HitboxConfig.velocityFactor = v))));
        modules.add(new ModuleEntry(Tab.COMBAT, "AimAssist",
                () -> HitboxConfig.aimAssist, v -> HitboxConfig.aimAssist = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AimAssist Settings")
                        .addSlider("FOV", 5.0, 60.0,
                                () -> HitboxConfig.aimFov, v -> HitboxConfig.aimFov = v)
                        .addSlider("Strength", 0.05, 1.0,
                                () -> HitboxConfig.aimStrength, v -> HitboxConfig.aimStrength = v))));
        modules.add(new ModuleEntry(Tab.COMBAT, "AutoWTap",
                () -> HitboxConfig.autoWTap, v -> HitboxConfig.autoWTap = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AutoWTap Settings")
                        .addSlider("Ticks", 1.0, 6.0,
                                () -> (double) HitboxConfig.wtapTicksSetting,
                                v -> HitboxConfig.wtapTicksSetting = (int) v))));
        modules.add(new ModuleEntry(Tab.COMBAT, "AutoShield",
                () -> HitboxConfig.autoShield, v -> HitboxConfig.autoShield = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "ShieldBreak",
                () -> HitboxConfig.shieldBreaker, v -> HitboxConfig.shieldBreaker = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "ReachHUD",
                () -> HitboxConfig.reachHud, v -> HitboxConfig.reachHud = v, null));

        modules.add(new ModuleEntry(Tab.RENDER, "ESP Block",
                () -> HitboxConfig.espBlock, v -> HitboxConfig.espBlock = v,
                () -> client.setScreen(new EspBlockSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.RENDER, "Player ESP",
                () -> HitboxConfig.playerEsp, v -> HitboxConfig.playerEsp = v, null));
        modules.add(new ModuleEntry(Tab.RENDER, "Mob ESP",
                () -> HitboxConfig.mobEsp, v -> HitboxConfig.mobEsp = v, null));
        modules.add(new ModuleEntry(Tab.RENDER, "Tracer",
                () -> HitboxConfig.tracer, v -> HitboxConfig.tracer = v, null));
        modules.add(new ModuleEntry(Tab.RENDER, "Nametag",
                () -> HitboxConfig.nametag, v -> HitboxConfig.nametag = v, null));

        modules.add(new ModuleEntry(Tab.MOVEMENT, "AutoSprint",
                () -> HitboxConfig.autoSprint, v -> HitboxConfig.autoSprint = v, null));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "Step",
                () -> HitboxConfig.step, v -> HitboxConfig.step = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Step Settings")
                        .addSlider("Height", 0.6, 2.5,
                                () -> HitboxConfig.stepHeight, v -> HitboxConfig.stepHeight = v))));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "Speed",
                () -> HitboxConfig.speed, v -> HitboxConfig.speed = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Speed Settings")
                        .addSlider("Multiplier", 1.0, 2.5,
                                () -> HitboxConfig.speedMultiplier,
                                v -> HitboxConfig.speedMultiplier = v))));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "NoFall",
                () -> HitboxConfig.noFall, v -> HitboxConfig.noFall = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "NoFall Settings")
                        .addSlider("Threshold", 1.0, 6.0,
                                () -> HitboxConfig.noFallThreshold,
                                v -> HitboxConfig.noFallThreshold = v))));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "Jesus",
                () -> HitboxConfig.jesus, v -> HitboxConfig.jesus = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Jesus Settings")
                        .addSlider("Boost", 0.01, 0.2,
                                () -> HitboxConfig.jesusBoost, v -> HitboxConfig.jesusBoost = v))));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "SafeWalk",
                () -> HitboxConfig.safeWalk, v -> HitboxConfig.safeWalk = v, null));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "BunnyHop",
                () -> HitboxConfig.bunnyHop, v -> HitboxConfig.bunnyHop = v, null));
        modules.add(new ModuleEntry(Tab.MOVEMENT, "SprintReset",
                () -> HitboxConfig.sprintReset, v -> HitboxConfig.sprintReset = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "SprintReset Settings")
                        .addSlider("Ticks", 1.0, 6.0,
                                () -> (double) HitboxConfig.sprintResetTicksSetting,
                                v -> HitboxConfig.sprintResetTicksSetting = (int) v))));

        modules.add(new ModuleEntry(Tab.PLAYER, "AutoTotem",
                () -> HitboxConfig.autoTotem, v -> HitboxConfig.autoTotem = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoEat",
                () -> HitboxConfig.autoEat, v -> HitboxConfig.autoEat = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoArmor",
                () -> HitboxConfig.autoArmor, v -> HitboxConfig.autoArmor = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "MidPearl",
                () -> HitboxConfig.middlePearl, v -> HitboxConfig.middlePearl = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoTool",
                () -> HitboxConfig.autoTool, v -> HitboxConfig.autoTool = v, null));
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoPotion",
                () -> HitboxConfig.autoPotion, v -> HitboxConfig.autoPotion = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AutoPotion Settings")
                        .addSlider("HP", 2.0, 18.0,
                                () -> HitboxConfig.autoPotionHp, v -> HitboxConfig.autoPotionHp = v))));
        modules.add(new ModuleEntry(Tab.PLAYER, "InvClean",
                () -> HitboxConfig.invCleaner, v -> HitboxConfig.invCleaner = v, null));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x66000000);

        int panelW = 100;
        int panelH = 260;
        int gap = 6;
        int totalW = panelW * 4 + gap * 3;
        int startX = this.width / 2 - totalW / 2;
        int startY = this.height / 2 - 140;

        String title = "Modules";
        int titleW = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, this.width / 2 - titleW / 2, startY - 16, 0xFFFFFFFF, true);

        drawCategory(context, mouseX, mouseY, startX, startY, panelW, panelH, Tab.COMBAT, "Combat");
        drawCategory(context, mouseX, mouseY, startX + (panelW + gap), startY, panelW, panelH, Tab.RENDER, "Render");
        drawCategory(context, mouseX, mouseY, startX + (panelW + gap) * 2, startY, panelW, panelH, Tab.MOVEMENT, "Movement");
        drawCategory(context, mouseX, mouseY, startX + (panelW + gap) * 3, startY, panelW, panelH, Tab.PLAYER, "Player");

        String hint = "Kiri = ON/OFF  |  Kanan = Setting";
        int hintW = this.textRenderer.getWidth(hint);
        context.drawText(this.textRenderer, hint, this.width / 2 - hintW / 2, startY + panelH + 10, 0xFFAAAAAA, true);
    }

    private void drawCategory(DrawContext context, int mouseX, int mouseY,
                              int x, int y, int w, int h, Tab tab, String title) {
        context.fill(x, y, x + w, y + 18, 0xFF4A4A55);
        context.fill(x, y + 18, x + w, y + h, 0xF0181820);
        context.fill(x, y, x + w, y + 1, 0xFF6A6A75);
        context.fill(x, y + h - 1, x + w, y + h, 0xFF3A3A50);
        context.fill(x, y, x + 1, y + h, 0xFF3A3A50);
        context.fill(x + w - 1, y, x + w, y + h, 0xFF3A3A50);

        int tw = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, x + (w - tw) / 2, y + 5, 0xFFFFFFFF, true);

        int row = 0;
        for (ModuleEntry m : modules) {
            if (m.tab != tab) continue;
            int ry = y + 24 + row * 16;
            if (ry + 14 > y + h - 4) break;
            boolean hovered = mouseX >= x + 3 && mouseX <= x + w - 3 && mouseY >= ry && mouseY <= ry + 14;
            if (hovered) context.fill(x + 2, ry - 1, x + w - 2, ry + 14, 0x55FFFFFF);
            boolean on = m.getter.getAsBoolean();
            context.fill(x + 6, ry + 4, x + 12, ry + 10, on ? 0xFF00FF55 : 0xFFFF3355);
            context.drawText(this.textRenderer, m.name, x + 16, ry + 3, on ? 0xFF55FF55 : 0xFFCCCCCC, true);
            row++;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int panelW = 100;
        int panelH = 260;
        int gap = 6;
        int totalW = panelW * 4 + gap * 3;
        int startX = this.width / 2 - totalW / 2;
        int startY = this.height / 2 - 140;

        Tab[] tabs = { Tab.COMBAT, Tab.RENDER, Tab.MOVEMENT, Tab.PLAYER };
        for (int t = 0; t < 4; t++) {
            int x = startX + t * (panelW + gap);
            int y = startY;
            int row = 0;
            for (ModuleEntry m : modules) {
                if (m.tab != tabs[t]) continue;
                int ry = y + 24 + row * 16;
                if (ry + 14 > y + panelH - 4) break;
                if (mouseX >= x + 3 && mouseX <= x + panelW - 3 && mouseY >= ry && mouseY <= ry + 14) {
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
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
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
