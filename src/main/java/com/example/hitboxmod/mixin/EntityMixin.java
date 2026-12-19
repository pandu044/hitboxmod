package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void hitboxmod$expand(CallbackInfoReturnable<Float> cir) {
        if (!HitboxConfig.enabled) return;
        Entity self = (Entity) (Object) this;
        if (self instanceof LivingEntity && self != MinecraftClient.getInstance().player) {
            cir.setReturnValue(cir.getReturnValue() + HitboxConfig.extra);
        }
    }
}
