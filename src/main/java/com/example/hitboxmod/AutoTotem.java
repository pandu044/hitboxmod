package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem implements ClientModInitializer {
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            if (!HitboxConfig.autoTotem || cooldown > 0) return;

            ClientPlayerEntity p = client.player;
            if (p == null || client.interactionManager == null) return;
            if (client.currentScreen != null) return;
            if (!p.getOffHandStack().isEmpty()) return;

            PlayerInventory inv = p.getInventory();
            for (int i = 0; i < 36; i++) {
                if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    int slot = i < 9 ? i + 36 : i;
                    client.interactionManager.clickSlot(
                        p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
                    cooldown = 4;
                    return;
                }
            }
        });
    }
}
