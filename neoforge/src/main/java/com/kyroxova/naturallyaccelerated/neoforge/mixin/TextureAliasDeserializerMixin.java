package com.kyroxova.naturallyaccelerated.neoforge.mixin;

import com.kyroxova.naturallyaccelerated.neoforge.TextureAliases;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockModel.Deserializer.class)
abstract class TextureAliasDeserializerMixin {
    @Inject(method = "parseTextureLocationOrReference", at = @At("RETURN"), cancellable = true)
    private static void naturallyacceleratedShareTextureAlias(
            CallbackInfoReturnable<Either<Material, String>> callback) {
        Either<Material, String> original = callback.getReturnValue();
        Either<Material, String> shared = TextureAliases.share(original);
        if (shared != original) {
            callback.setReturnValue(shared);
        }
    }
}
