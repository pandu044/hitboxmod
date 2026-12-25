package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true)
    private void hitboxmod$forceFullCooldown(float baseTime, CallbackInfoReturnable<Float> cir) {
        if (!HitboxConfig.spearBoost) return;

        LivingEntity self = (LivingEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        if (self != client.player) return;

        ItemStack main = client.player.getMainHandStack();
        if (isSpear(main)) {
            cir.setReturnValue(1.0f); // selalu siap serang
        }
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.isOf(Items.WOODEN_SPEAR)
                || stack.isOf(Items.STONE_SPEAR)
                || stack.isOf(Items.COPPER_SPEAR)
                || stack.isOf(Items.IRON_SPEAR)
                || stack.isOf(Items.GOLDEN_SPEAR)
                || stack.isOf(Items.DIAMOND_SPEAR)
                || stack.isOf(Items.NETHERITE_SPEAR)
                || stack.getItem().toString().toLowerCase().contains("spear");
    }
}
