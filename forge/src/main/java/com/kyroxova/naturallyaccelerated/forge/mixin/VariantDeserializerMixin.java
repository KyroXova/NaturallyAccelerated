package com.kyroxova.naturallyaccelerated.forge.mixin;

import com.kyroxova.naturallyaccelerated.forge.VariantLocations;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Variant.Deserializer.class)
abstract class VariantDeserializerMixin {
    @Inject(method = "getModel", at = @At("RETURN"), cancellable = true)
    private void naturallyacceleratedShareModelLocation(CallbackInfoReturnable<ResourceLocation> callback) {
        ResourceLocation original = callback.getReturnValue();
        ResourceLocation shared = VariantLocations.share(original);
        if (shared != original) {
            callback.setReturnValue(shared);
        }
    }
}
