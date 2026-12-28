package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class KillAuraSettingsScreen extends Screen {
    private final Screen parent;

    public KillAuraSettingsScreen(Screen parent) {
        super(Text.literal("KillAura Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 30;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(HitboxConfig.killAuraPlayersOnly ? "Target: Players Only" : "Target: Players + Mobs"),
                b -> {
                    HitboxConfig.killAuraPlayersOnly = !HitboxConfig.killAuraPlayersOnly;
                    b.setMessage(Text.literal(HitboxConfig.killAuraPlayersOnly ? "Target: Players Only" : "Target: Players + Mobs"));
                }
        ).dimensions(cx - 100, top, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.client.setScreen(parent))
                .dimensions(cx - 50, top + 40, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x66000000);

        int cx = this.width / 2;
        int top = this.height / 2 - 30;

        context.fill(cx - 120, top - 40, cx + 120, top + 80, 0xF0181820);
        context.fill(cx - 120, top - 40, cx + 120, top - 22, 0xFF4A4A55);

        String title = "KillAura Settings";
        int tw = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, cx - tw / 2, top - 34, 0xFFFFFFFF, true);

        String hint = "Players Only = hanya player | Players + Mobs = semua";
        int hw = this.textRenderer.getWidth(hint);
        context.drawText(this.textRenderer, hint, cx - hw / 2, top + 28, 0xFFAAAAAA, true);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
