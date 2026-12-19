package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class HitboxMod implements ClientModInitializer {
    public static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("hitboxmod", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.hitboxmod.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, cat));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HitboxScreen());
                }
            }

            if (client.player == null) return;

            double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;

            EntityAttributeInstance inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
            if (inst != null && inst.getBaseValue() != reach) {
                inst.setBaseValue(reach);
            }

            MinecraftServer server = client.getServer();
            if (server != null) {
                UUID id = client.player.getUuid();
                double serverReach = HitboxConfig.enabled ? reach + HitboxConfig.extra + 1.5 : 3.0;
                server.execute(() -> {
                    ServerPlayerEntity sp = server.getPlayerManager().getPlayer(id);
                    if (sp == null) return;
                    EntityAttributeInstance si = sp.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
                    if (si != null && si.getBaseValue() != serverReach) {
                        si.setBaseValue(serverReach);
                    }
                });
            }
        });
    }
}
