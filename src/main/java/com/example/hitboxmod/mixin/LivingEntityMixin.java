package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true, require = 0)
    private void hitboxmod$fullCooldownYarn(float baseTime, CallbackInfoReturnable<Float> cir) {
        forceFull(cir);
    }

    @Inject(method = "method_7261", at = @At("HEAD"), cancellable = true, require = 0)
    private void hitboxmod$fullCooldownInter(float baseTime, CallbackInfoReturnable<Float> cir) {
        forceFull(cir);
    }

    private void forceFull(CallbackInfoReturnable<Float> cir) {
        if (!HitboxConfig.lungeMacro) return;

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
        return stack.getItem().toString().toLowerCase().contains("spear");
    }
}
