package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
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
        int y;

        // PVP
        y = top + 28;
        addToggle(leftX, y, btnW, btnH, "Hitbox",
                () -> HitboxConfig.enabled, v -> HitboxConfig.enabled = v,
                () -> this.client.setScreen(new HitboxSettingsScreen(this)), false);
        y += gap;
        addToggle(leftX, y, btnW, btnH, "Kill Aura",
                () -> HitboxConfig.killAura, v -> HitboxConfig.killAura = v, null, false);
        y += gap;
        addToggle(leftX, y, btnW, btnH, "Target Players",
                () -> HitboxConfig.killAuraPlayersOnly, v -> HitboxConfig.killAuraPlayersOnly = v, null, false);

        // PLAYER
        y = top + 28;
        addToggle(rightX, y, btnW, btnH, "Auto Totem",
                () -> HitboxConfig.autoTotem, v -> HitboxConfig.autoTotem = v, null, false);
        y += gap;
        addToggle(rightX, y, btnW, btnH, "Auto Mace",
                () -> HitboxConfig.autoMace, v -> HitboxConfig.autoMace = v,
                () -> this.client.setScreen(new MaceSettingsScreen(this)), false);
        y += gap;
        addToggle(rightX, y, btnW, btnH, "Spear Boost",
                () -> HitboxConfig.spearBoost, v -> HitboxConfig.spearBoost = v, null, false);
        y += gap;
        // ESP: kiri = setting, kanan = toggle
        addToggle(rightX, y, btnW, btnH, "ESP Block",
                () -> HitboxConfig.espBlock, v -> HitboxConfig.espBlock = v,
                () -> this.client.setScreen(new EspBlockSettingsScreen(this)), true);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx - 50, top + 200, 100, 20).build());
    }

    private void addToggle(int x, int y, int w, int h, String name,
                           java.util.function.BooleanSupplier get,
                           java.util.function.Consumer<Boolean> set,
                           Runnable settings,
                           boolean invert) {
        ButtonWidget btn = ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            // klik kiri default dari builder
            if (invert) {
                if (settings != null) settings.run();
            } else {
                set.accept(!get.getAsBoolean());
                b.setMessage(label(name, get.getAsBoolean()));
            }
        }).dimensions(x, y, w, h).build();

        // simpan data di narrate message trick: pakai field custom via wrapper di mouseClicked screen
        this.addDrawableChild(btn);
        // daftar untuk right-click di mouseClicked
        toggleEntries.add(new ToggleEntry(btn, name, get, set, settings, invert));
    }

    private static Text label(String name, boolean on) {
        return Text.literal(on ? "§a" + name + " §7[§aON§7]" : "§c" + name + " §7[§cOFF§7]");
    }

    private final java.util.List<ToggleEntry> toggleEntries = new java.util.ArrayList<>();

    private record ToggleEntry(ButtonWidget btn, String name,
                               java.util.function.BooleanSupplier get,
                               java.util.function.Consumer<Boolean> set,
                               Runnable settings, boolean invert) {}

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // handle klik kanan untuk toggle / setting
        if (button == 1) {
            for (ToggleEntry e : toggleEntries) {
                if (mouseX >= e.btn.getX() && mouseX < e.btn.getX() + e.btn.getWidth()
                        && mouseY >= e.btn.getY() && mouseY < e.btn.getY() + e.btn.getHeight()) {
                    if (e.invert) {
                        // ESP: kanan = ON/OFF
                        e.set.accept(!e.get.getAsBoolean());
                        e.btn.setMessage(label(e.name, e.get.getAsBoolean()));
                    } else if (e.settings != null) {
                        // normal: kanan = setting
                        e.settings.run();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 110;
        context.fill(cx - 175, top - 10, cx + 175, top + 230, 0xE0101018);
        context.fill(cx - 175, top - 10, cx + 175, top - 9, 0xFF3A3A50);
        context.fill(cx - 175, top + 229, cx + 175, top + 230, 0xFF3A3A50);
        context.fill(cx - 175, top - 10, cx - 174, top + 230, 0xFF3A3A50);
        context.fill(cx + 174, top - 10, cx + 175, top + 230, 0xFF3A3A50);
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lHITBOX MOD", cx, top, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§6§lPVP", cx - 160, top + 14, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§b§lPLAYER", cx + 10, top + 14, 0xFFFFFF);
        context.fill(cx - 1, top + 24, cx + 1, top + 180, 0xFF3A3A50);
        context.drawCenteredTextWithShadow(this.textRenderer,
                "§7ESP: Kanan=ON/OFF  Kiri=Setting", cx, top + 215, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
