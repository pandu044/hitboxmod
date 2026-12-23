package com.example.hitboxmod.mixin;

import com.example.hitboxmod.HitboxConfig;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public class EntityMixin {

    // method_5829 = getBoundingBox (intermediary 1.21.11)
    @Inject(method = "method_5829", at = @At("RETURN"), cancellable = true)
    private void hitboxmod$expand(CallbackInfoReturnable<class_238> cir) {
        if (!HitboxConfig.enabled) return;
        if (HitboxConfig.extra <= 0) return;

        class_1297 self = (class_1297) (Object) this;
        if (!(self instanceof class_1309)) return;

        class_310 client = class_310.method_1551();
        if (client != null && client.field_1724 != null && self == client.field_1724) return;

        class_238 original = cir.getReturnValue();
        if (original == null) return;

        cir.setReturnValue(original.method_1014(HitboxConfig.extra));
    }
}
