package com.example.hitboxmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class SimpleSettingsScreen extends Screen {

    private final Screen parent;
    private final String titleText;
    private final List<SliderDef> defs = new ArrayList<>();

    public SimpleSettingsScreen(Screen parent, String titleText) {
        super(Text.literal(titleText));
        this.parent = parent;
        this.titleText = titleText;
    }

    public SimpleSettingsScreen addSlider(String label, double min, double max,
                                          DoubleSupplier getter, DoubleConsumer setter) {
        defs.add(new SliderDef(label, min, max, getter, setter));
        return this;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 60;

        for (SliderDef d : defs) {
            double range = d.max - d.min;
            double value = range <= 0 ? 0 : (d.getter.getAsDouble() - d.min) / range;
            value = Math.max(0, Math.min(1, value));

            final SliderDef def = d;
            this.addDrawableChild(new SliderWidget(cx - 100, y, 200, 20,
                    Text.literal(def.label + ": " + format(def.getter.getAsDouble())), value) {
                @Override
                protected void updateMessage() {
                    setMessage(Text.literal(def.label + ": " + format(def.getter.getAsDouble())));
                }

                @Override
                protected void applyValue() {
                    double v = def.min + this.value * (def.max - def.min);
                    v = Math.round(v * 100.0) / 100.0;
                    def.setter.accept(v);
                }
            });
            y += 26;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> {
            if (this.client != null) {
                this.client.setScreen(parent);
            }
        }).dimensions(cx - 50, y + 10, 100, 20).build());
    }

    private static String format(double v) {
        if (Math.abs(v - Math.round(v)) < 0.001) {
            return String.valueOf((int) Math.round(v));
        }
        return String.format("%.2f", v);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
        context.fill(this.width / 2 - 120, this.height / 2 - 90,
                this.width / 2 + 120, this.height / 2 + 90, 0xF0181820);
        int tw = this.textRenderer.getWidth(titleText);
        context.drawText(this.textRenderer, titleText,
                this.width / 2 - tw / 2, this.height / 2 - 80, 0xFFFFFFFF, true);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private record SliderDef(String label, double min, double max,
                             DoubleSupplier getter, DoubleConsumer setter) {}
}
