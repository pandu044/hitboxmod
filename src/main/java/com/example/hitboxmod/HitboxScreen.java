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

    private enum Tab { COMBAT, RENDER, PLAYER }

    private final List<ModuleEntry> modules = new ArrayList<>();

    public HitboxScreen() {
        super(Text.literal("Modules"));
    }

    @Override
    protected void init() {
        modules.clear();

        // COMBAT
        modules.add(new ModuleEntry(Tab.COMBAT, "KillAura",
                () -> HitboxConfig.killAura, v -> HitboxConfig.killAura = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "Hitbox",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "Reach",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> client.setScreen(new HitboxSettingsScreen(this))));
        modules.add(new ModuleEntry(Tab.COMBAT, "TargetPlayers",
                () -> HitboxConfig.killAuraPlayersOnly, v -> HitboxConfig.killAuraPlayersOnly = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "SpearBoost",
                () -> HitboxConfig.spearBoost, v -> HitboxConfig.spearBoost = v, null));
        modules.add(new ModuleEntry(Tab.COMBAT, "AutoMace",
                () -> HitboxConfig.autoMace, v -> HitboxConfig.autoMace = v,
                () -> client.setScreen(new MaceSettingsScreen(this))));

        // RENDER
        modules.add(new ModuleEntry(Tab.RENDER, "ESP Block",
                () -> HitboxConfig.espBlock, v -> HitboxConfig.espBlock = v,
                () -> client.setScreen(new EspBlockSettingsScreen(this))));

        // PLAYER
        modules.add(new ModuleEntry(Tab.PLAYER, "AutoTotem",
                () -> HitboxConfig.autoTotem, v -> HitboxConfig.autoTotem = v, null));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x66000000);

        int panelW = 120;
        int panelH = 160;
        int gap = 6;
        int startX = this.width / 2 - (panelW * 3 + gap * 2) / 2;
        int startY = this.height / 2 - 100;

        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lModules", this.width / 2, startY - 18, 0xFFFFFF);

        drawCategory(context, mouseX, mouseY, startX, startY, panelW, panelH, Tab.COMBAT, "Combat");
        drawCategory(context, mouseX, mouseY, startX + panelW + gap, startY, panelW, panelH, Tab.RENDER, "Render");
        drawCategory(context, mouseX, mouseY, startX + (panelW + gap) * 2, startY, panelW, panelH, Tab.PLAYER, "Player");

        context.drawCenteredTextWithShadow(this.textRenderer,
                "§7Klik kiri = ON/OFF   |   Klik kanan = Setting",
                this.width / 2, startY + panelH + 14, 0xAAAAAA);
    }

    private void drawCategory(DrawContext context, int mouseX, int mouseY,
                              int x, int y, int w, int h, Tab tab, String title) {
        // Header abu-abu
        context.fill(x, y, x + w, y + 16, 0xFF4A4A55);
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§l" + title, x + w / 2, y + 4, 0xFFFFFF);

        // Body
        context.fill(x, y + 16, x + w, y + h, 0xE0181820);
        // Border
        context.fill(x, y, x + w, y + 1, 0xFF6A6A75);
        context.fill(x, y + h - 1, x + w, y + h, 0xFF3A3A50);
        context.fill(x, y, x + 1, y + h, 0xFF3A3A50);
        context.fill(x + w - 1, y, x + w, y + h, 0xFF3A3A50);

        int row = 0;
        for (ModuleEntry m : modules) {
            if (m.tab != tab) continue;

            int ry = y + 20 + row * 14;
            boolean hovered = mouseX >= x + 4 && mouseX <= x + w - 4
                    && mouseY >= ry && mouseY <= ry + 12;

            if (hovered) {
                context.fill(x + 2, ry - 1, x + w - 2, ry + 12, 0x44FFFFFF);
            }

            boolean on = m.getter.getAsBoolean();
            int dotColor = on ? 0xFF00FF55 : 0xFFFF3355;
            context.fill(x + 6, ry + 3, x + 12, ry + 9, dotColor);

            String name = (on ? "§a" : "§7") + m.name;
            context.drawTextWithShadow(this.textRenderer, name, x + 16, ry + 2, 0xFFFFFF);

            row++;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int panelW = 120;
        int panelH = 160;
        int gap = 6;
        int startX = this.width / 2 - (panelW * 3 + gap * 2) / 2;
        int startY = this.height / 2 - 100;

        Tab[] tabs = { Tab.COMBAT, Tab.RENDER, Tab.PLAYER };
        for (int t = 0; t < 3; t++) {
            int x = startX + t * (panelW + gap);
            int y = startY;
            int row = 0;
            for (ModuleEntry m : modules) {
                if (m.tab != tabs[t]) continue;
                int ry = y + 20 + row * 14;
                if (mouseX >= x + 4 && mouseX <= x + panelW - 4
                        && mouseY >= ry && mouseY <= ry + 12) {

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
