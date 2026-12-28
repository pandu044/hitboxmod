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

    // Yarn name
    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true, require = 0)
    private void hitboxmod$fullCooldownYarn(float baseTime, CallbackInfoReturnable<Float> cir) {
        forceFull(cir);
    }

    // Intermediary name (1.21.x)
    @Inject(method = "method_7261", at = @At("HEAD"), cancellable = true, require = 0)
    private void hitboxmod$fullCooldownInter(float baseTime, CallbackInfoReturnable<Float> cir) {
        forceFull(cir);
    }

    private void forceFull(CallbackInfoReturnable<Float> cir) {
        if (!HitboxConfig.spearBoost) return;

        LivingEntity self = (LivingEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        if (self != client.player) return;

        ItemStack main = client.player.getMainHandStack();
        if (isSpear(main)) {
            cir.setReturnValue(1.0f);
        }
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        try {
            return stack.isOf(Items.WOODEN_SPEAR)
                    || stack.isOf(Items.STONE_SPEAR)
                    || stack.isOf(Items.COPPER_SPEAR)
                    || stack.isOf(Items.IRON_SPEAR)
                    || stack.isOf(Items.GOLDEN_SPEAR)
                    || stack.isOf(Items.DIAMOND_SPEAR)
                    || stack.isOf(Items.NETHERITE_SPEAR);
        } catch (Throwable t) {
            return stack.getItem().toString().toLowerCase().contains("spear");
        }
    }
}
