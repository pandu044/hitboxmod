package com.example.hitboxmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class HitboxScreen extends Screen {

    public HitboxScreen() {
        super(Text.literal("Hitbox Mod"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 100;
        int leftX = cx - 160;
        int rightX = cx + 10;
        int btnW = 150;
        int btnH = 20;
        int gap = 24;
        int y;

        // ===== PVP =====
        y = top + 28;
        this.addDrawableChild(new ToggleButton(leftX, y, btnW, btnH,
                "Hitbox",
                () -> HitboxConfig.enabled,
                v -> HitboxConfig.enabled = v,
                () -> this.client.setScreen(new HitboxSettingsScreen(this))
        ));
        y += gap;

        this.addDrawableChild(new ToggleButton(leftX, y, btnW, btnH,
                "Kill Aura",
                () -> HitboxConfig.killAura,
                v -> HitboxConfig.killAura = v,
                null
        ));
        y += gap;

        this.addDrawableChild(new ToggleButton(leftX, y, btnW, btnH,
                "Target Players",
                () -> HitboxConfig.killAuraPlayersOnly,
                v -> HitboxConfig.killAuraPlayersOnly = v,
                null
        ));

        // ===== PLAYER =====
        y = top + 28;
        this.addDrawableChild(new ToggleButton(rightX, y, btnW, btnH,
                "Auto Totem",
                () -> HitboxConfig.autoTotem,
                v -> HitboxConfig.autoTotem = v,
                null
        ));
        y += gap;

        this.addDrawableChild(new ToggleButton(rightX, y, btnW, btnH,
                "Auto Mace",
                () -> HitboxConfig.autoMace,
                v -> HitboxConfig.autoMace = v,
                () -> this.client.setScreen(new MaceSettingsScreen(this))
        ));
        y += gap;

        this.addDrawableChild(new ToggleButton(rightX, y, btnW, btnH,
                "Spear Boost",
                () -> HitboxConfig.spearBoost,
                v -> HitboxConfig.spearBoost = v,
                null
        ));

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx - 50, top + 180, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int top = this.height / 2 - 100;

        context.fill(cx - 175, top - 10, cx + 175, top + 210, 0xE0101018);
        context.fill(cx - 175, top - 10, cx + 175, top - 9, 0xFF3A3A50);
        context.fill(cx - 175, top + 209, cx + 175, top + 210, 0xFF3A3A50);
        context.fill(cx - 175, top - 10, cx - 174, top + 210, 0xFF3A3A50);
        context.fill(cx + 174, top - 10, cx + 175, top + 210, 0xFF3A3A50);

        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lHITBOX MOD", cx, top, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§6§lPVP", cx - 160, top + 14, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§b§lPLAYER", cx + 10, top + 14, 0xFFFFFF);
        context.fill(cx - 1, top + 24, cx + 1, top + 160, 0xFF3A3A50);

        context.drawCenteredTextWithShadow(this.textRenderer,
                "§7Klik kiri: ON/OFF  |  Klik kanan: Setting", cx, top + 195, 0xAAAAAA);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class ToggleButton extends ButtonWidget {
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;
        private final Runnable onRightClick;
        private final String name;

        public ToggleButton(int x, int y, int w, int h, String name,
                            BooleanSupplier getter,
                            Consumer<Boolean> setter,
                            Runnable onRightClick) {
            super(x, y, w, h, Text.literal(""), b -> {}, DEFAULT_NARRATION_SUPPLIER);
            this.name = name;
            this.getter = getter;
            this.setter = setter;
            this.onRightClick = onRightClick;
            refreshMessage();
        }

        private void refreshMessage() {
            boolean on = getter.getAsBoolean();
            setMessage(Text.literal(on
                    ? "§a" + name + " §7[§aON§7]"
                    : "§c" + name + " §7[§cOFF§7]"));
        }

        @Override
        public void onPress() {
            setter.accept(!getter.getAsBoolean());
            refreshMessage();
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!this.active || !this.visible) return false;
            if (mouseX < this.getX() || mouseY < this.getY()
                    || mouseX >= this.getX() + this.getWidth()
                    || mouseY >= this.getY() + this.getHeight()) {
                return false;
            }

            if (button == 0) {
                this.playDownSound(MinecraftClient.getInstance().getSoundManager());
                onPress();
                return true;
            }

            if (button == 1 && onRightClick != null) {
                this.playDownSound(MinecraftClient.getInstance().getSoundManager());
                onRightClick.run();
                return true;
            }

            return false;
        }
    }
}
