package com.example.hitboxmod;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class HitboxScreen extends Screen {

    private enum Tab { COMBAT, RENDER, MOVEMENT, PLAYER }

    private final List<ModuleEntry> modules = new ArrayList<>();
    private final Map<String, Float> toggleAnim = new HashMap<>();
    private float openProgress = 0f;
    private boolean closing = false;

    public HitboxScreen() {
        super(Text.literal("Modules"));
    }

    @Override
    protected void init() {
        openProgress = 0f;
        closing = false;
        modules.clear();
        toggleAnim.clear();

        add(Tab.COMBAT, "KillAura", () -> HitboxConfig.killAura, v -> HitboxConfig.killAura = v,
                () -> client.setScreen(new KillAuraSettingsScreen(this)));
        add(Tab.COMBAT, "Hitbox", () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this)));
        add(Tab.COMBAT, "Reach", () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this)));
        add(Tab.COMBAT, "SpearBoost", () -> HitboxConfig.spearBoost, v -> HitboxConfig.spearBoost = v, null);
        add(Tab.COMBAT, "AutoMace", () -> HitboxConfig.autoMace, v -> HitboxConfig.autoMace = v,
                () -> client.setScreen(new MaceSettingsScreen(this)));
        add(Tab.COMBAT, "TriggerBot", () -> HitboxConfig.triggerBot, v -> HitboxConfig.triggerBot = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "TriggerBot Settings")
                        .addSlider("Cooldown", 0.5, 1.0,
                                () -> HitboxConfig.triggerBotCooldown,
                                v -> HitboxConfig.triggerBotCooldown = v)));
        add(Tab.COMBAT, "Criticals", () -> HitboxConfig.criticals, v -> HitboxConfig.criticals = v, null);
        add(Tab.COMBAT, "Velocity", () -> HitboxConfig.velocity, v -> HitboxConfig.velocity = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Velocity Settings")
                        .addSlider("Factor", 0.0, 1.0,
                                () -> HitboxConfig.velocityFactor,
                                v -> HitboxConfig.velocityFactor = v)));
        add(Tab.COMBAT, "AimAssist", () -> HitboxConfig.aimAssist, v -> HitboxConfig.aimAssist = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AimAssist Settings")
                        .addSlider("FOV", 5.0, 60.0, () -> HitboxConfig.aimFov, v -> HitboxConfig.aimFov = v)
                        .addSlider("Strength", 0.05, 1.0, () -> HitboxConfig.aimStrength, v -> HitboxConfig.aimStrength = v)));
        add(Tab.COMBAT, "AutoWTap", () -> HitboxConfig.autoWTap, v -> HitboxConfig.autoWTap = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AutoWTap Settings")
                        .addSlider("Ticks", 1.0, 6.0,
                                () -> (double) HitboxConfig.wtapTicksSetting,
                                v -> HitboxConfig.wtapTicksSetting = (int) v)));
        add(Tab.COMBAT, "AutoShield", () -> HitboxConfig.autoShield, v -> HitboxConfig.autoShield = v, null);
        add(Tab.COMBAT, "ShieldBreak", () -> HitboxConfig.shieldBreaker, v -> HitboxConfig.shieldBreaker = v, null);
        add(Tab.COMBAT, "ReachHUD", () -> HitboxConfig.reachHud, v -> HitboxConfig.reachHud = v, null);

        add(Tab.RENDER, "ESP Block", () -> HitboxConfig.espBlock, v -> HitboxConfig.espBlock = v,
                () -> client.setScreen(new EspBlockSettingsScreen(this)));
        add(Tab.RENDER, "Player ESP", () -> HitboxConfig.playerEsp, v -> HitboxConfig.playerEsp = v, null);
        add(Tab.RENDER, "Mob ESP", () -> HitboxConfig.mobEsp, v -> HitboxConfig.mobEsp = v, null);
        add(Tab.RENDER, "Tracer", () -> HitboxConfig.tracer, v -> HitboxConfig.tracer = v, null);
        add(Tab.RENDER, "Nametag", () -> HitboxConfig.nametag, v -> HitboxConfig.nametag = v, null);

        add(Tab.MOVEMENT, "AutoSprint", () -> HitboxConfig.autoSprint, v -> HitboxConfig.autoSprint = v, null);
        add(Tab.MOVEMENT, "Step", () -> HitboxConfig.step, v -> HitboxConfig.step = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Step Settings")
                        .addSlider("Height", 0.6, 2.5, () -> HitboxConfig.stepHeight, v -> HitboxConfig.stepHeight = v)));
        add(Tab.MOVEMENT, "Speed", () -> HitboxConfig.speed, v -> HitboxConfig.speed = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Speed Settings")
                        .addSlider("Multiplier", 1.0, 2.5,
                                () -> HitboxConfig.speedMultiplier, v -> HitboxConfig.speedMultiplier = v)));
        add(Tab.MOVEMENT, "NoFall", () -> HitboxConfig.noFall, v -> HitboxConfig.noFall = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "NoFall Settings")
                        .addSlider("Threshold", 1.0, 6.0,
                                () -> HitboxConfig.noFallThreshold, v -> HitboxConfig.noFallThreshold = v)));
        add(Tab.MOVEMENT, "Jesus", () -> HitboxConfig.jesus, v -> HitboxConfig.jesus = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "Jesus Settings")
                        .addSlider("Boost", 0.01, 0.2, () -> HitboxConfig.jesusBoost, v -> HitboxConfig.jesusBoost = v)));
        add(Tab.MOVEMENT, "SafeWalk", () -> HitboxConfig.safeWalk, v -> HitboxConfig.safeWalk = v, null);
        add(Tab.MOVEMENT, "BunnyHop", () -> HitboxConfig.bunnyHop, v -> HitboxConfig.bunnyHop = v, null);
        add(Tab.MOVEMENT, "SprintReset", () -> HitboxConfig.sprintReset, v -> HitboxConfig.sprintReset = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "SprintReset Settings")
                        .addSlider("Ticks", 1.0, 6.0,
                                () -> (double) HitboxConfig.sprintResetTicksSetting,
                                v -> HitboxConfig.sprintResetTicksSetting = (int) v)));

        add(Tab.PLAYER, "AutoTotem", () -> HitboxConfig.autoTotem, v -> HitboxConfig.autoTotem = v, null);
        add(Tab.PLAYER, "AutoEat", () -> HitboxConfig.autoEat, v -> HitboxConfig.autoEat = v, null);
        add(Tab.PLAYER, "AutoArmor", () -> HitboxConfig.autoArmor, v -> HitboxConfig.autoArmor = v, null);
        add(Tab.PLAYER, "MidPearl", () -> HitboxConfig.middlePearl, v -> HitboxConfig.middlePearl = v, null);
        add(Tab.PLAYER, "AutoTool", () -> HitboxConfig.autoTool, v -> HitboxConfig.autoTool = v, null);
        add(Tab.PLAYER, "AutoPotion", () -> HitboxConfig.autoPotion, v -> HitboxConfig.autoPotion = v,
                () -> client.setScreen(new SimpleSettingsScreen(this, "AutoPotion Settings")
                        .addSlider("HP", 2.0, 18.0, () -> HitboxConfig.autoPotionHp, v -> HitboxConfig.autoPotionHp = v)));
        add(Tab.PLAYER, "InvClean", () -> HitboxConfig.invCleaner, v -> HitboxConfig.invCleaner = v, null);

        for (ModuleEntry m : modules) {
            toggleAnim.put(m.name, m.getter.getAsBoolean() ? 1f : 0f);
        }
    }

    private void add(Tab tab, String name, BooleanSupplier get, Consumer<Boolean> set, Runnable settings) {
        modules.add(new ModuleEntry(tab, name, get, set, settings));
    }

    private void playClick() {
        if (client == null) {
            return;
        }
        try {
            client.getSoundManager().play(
                    PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f));
        } catch (Throwable t) {
            try {
                if (client.player != null) {
                    client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static float easeOut(float t) {
        float u = 1f - t;
        return 1f - u * u * u;
    }

    @Override
    public void close() {
        if (!closing) {
            closing = true;
            playClick();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (closing) {
            openProgress = Math.max(0f, openProgress - delta * 0.14f);
            if (openProgress <= 0.01f) {
                if (client != null) {
                    client.setScreen(null);
                }
                return;
            }
        } else {
            openProgress = Math.min(1f, openProgress + delta * 0.12f);
        }

        float e = easeOut(openProgress);
        int slide = (int) ((1f - e) * 120);

        for (ModuleEntry m : modules) {
            float target = m.getter.getAsBoolean() ? 1f : 0f;
            float cur = toggleAnim.getOrDefault(m.name, target);
            cur += (target - cur) * Math.min(1f, delta * 0.35f);
            toggleAnim.put(m.name, cur);
        }

        context.fill(0, 0, this.width, this.height, 0x66000000);

        int panelW = 100;
        int panelH = 260;
        int gap = 6;
        int totalW = panelW * 4 + gap * 3;
        int startX = this.width / 2 - totalW / 2;
        int startY = this.height / 2 - 140 + slide;

        int titleAlpha = ((int) (e * 255) << 24) | 0xFFFFFF;
        String title = "Modules";
        int titleW = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, this.width / 2 - titleW / 2, startY - 16, titleAlpha, true);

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
        context.fill(x, y, x + w, y + 18, 0xFF3D3D4A);
        context.fill(x, y + 18, x + w, y + h, 0xE014141C);
        context.fill(x, y, x + w, y + 1, 0xFF6A6A7A);
        context.fill(x, y + h - 1, x + w, y + h, 0xFF2A2A38);
        context.fill(x, y, x + 1, y + h, 0xFF2A2A38);
        context.fill(x + w - 1, y, x + w, y + h, 0xFF2A2A38);

        int tw = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, x + (w - tw) / 2, y + 5, 0xFFE8E8F0, true);

        int row = 0;
        for (ModuleEntry m : modules) {
            if (m.tab != tab) continue;
            int ry = y + 24 + row * 16;
            if (ry + 14 > y + h - 4) break;

            boolean hovered = mouseX >= x + 3 && mouseX <= x + w - 3 && mouseY >= ry && mouseY <= ry + 14;
            if (hovered) {
                context.fill(x + 2, ry - 1, x + w - 2, ry + 14, 0x33FFFFFF);
            }

            float anim = toggleAnim.getOrDefault(m.name, m.getter.getAsBoolean() ? 1f : 0f);
            int size = 4 + (int) (anim * 2);
            int cx = x + 9;
            int cy = ry + 7;
            int r = (int) (0xFF + (0x00 - 0xFF) * anim);
            int g = (int) (0x33 + (0xFF - 0x33) * anim);
            int b = 0x55;
            int col = 0xFF000000 | (r << 16) | (g << 8) | b;
            context.fill(cx - size / 2, cy - size / 2, cx + size / 2 + 1, cy + size / 2 + 1, col);

            int textCol = anim > 0.5f ? 0xFF66FF88 : 0xFFB0B0B8;
            context.drawText(this.textRenderer, m.name, x + 16, ry + 3, textCol, true);
            row++;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) {
            return true;
        }

        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        float e = easeOut(openProgress);
        int slide = (int) ((1f - e) * 120);

        int panelW = 100;
        int panelH = 260;
        int gap = 6;
        int totalW = panelW * 4 + gap * 3;
        int startX = this.width / 2 - totalW / 2;
        int startY = this.height / 2 - 140 + slide;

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
                        playClick();
                        return true;
                    }
                    if (button == 1 && m.onSettings != null) {
                        playClick();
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
