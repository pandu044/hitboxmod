package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HitboxMod implements ClientModInitializer {

    public static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        try {
            EspBlockRenderer.register();
        } catch (Throwable ignored) {}

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitboxmod.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                KeyBinding.Category.create(Identifier.of("hitboxmod", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HitboxScreen());
                }
            }
            if (client.player == null) return;

            try { FeatureHandlers.applyReach(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoTotem) FeatureHandlers.autoTotem(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.killAura) FeatureHandlers.killAura(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoMace) FeatureHandlers.autoMace(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.spearBoost) FeatureHandlers.spearBoost(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoSprint) FeatureHandlers.autoSprint(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.step) FeatureHandlers.step(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.triggerBot) FeatureHandlers.triggerBot(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoEat) FeatureHandlers.autoEat(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.velocity) FeatureHandlers.velocity(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.middlePearl) FeatureHandlers.middlePearl(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.speed) FeatureHandlers.speed(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.noFall) FeatureHandlers.noFall(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.jesus) FeatureHandlers.jesus(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.bunnyHop) FeatureHandlers.bunnyHop(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.aimAssist) FeatureHandlers.aimAssist(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.boatFly) FeatureHandlers.boatFly(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoWeb) FeatureHandlers.autoWeb(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.flight) FeatureHandlers.flight(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.scaffold) FeatureHandlers.scaffold(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoCrystal) FeatureHandlers.autoCrystal(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.anchorAssist) FeatureHandlers.anchorAssist(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.criticals2) FeatureHandlers.criticals2(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.noRender) FeatureHandlers.noRender(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.fakePlayer) FeatureHandlers.fakePlayer(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoWTap) FeatureHandlers.autoWTap(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoShield) FeatureHandlers.autoShield(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.shieldBreaker) FeatureHandlers.shieldBreaker(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.safeWalk) FeatureHandlers.safeWalk(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.sprintReset) FeatureHandlers.sprintReset(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoArmor) FeatureHandlers.autoArmor(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoTool) FeatureHandlers.autoTool(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoPotion) FeatureHandlers.autoPotion(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.invCleaner) FeatureHandlers.invCleaner(client); } catch (Exception ignored) {}
        });

        HudRenderCallback.EVENT.register((context, tick) -> {
            try { if (HitboxConfig.playerEsp) FeatureHandlers.renderPlayerEsp(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.reachCircle) FeatureHandlers.renderReachCircle(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.reachHud) FeatureHandlers.renderReachHud(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.mobEsp) FeatureHandlers.renderMobEsp(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.tracer) FeatureHandlers.renderTracer(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.nametag) FeatureHandlers.renderNametag(context); } catch (Exception ignored) {}
        });
    }
}
