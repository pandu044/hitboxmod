package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void hitboxmod$expand(CallbackInfoReturnable<Box> cir) {
        if (!HitboxConfig.enabled) return;
        if (HitboxConfig.extra <= 0) return;

        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null && self == client.player) return;

        Box original = cir.getReturnValue();
        if (original == null) return;

        cir.setReturnValue(original.expand(HitboxConfig.extra));
    }
}
