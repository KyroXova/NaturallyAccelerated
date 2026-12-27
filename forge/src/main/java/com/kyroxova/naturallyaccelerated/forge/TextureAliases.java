package com.kyroxova.naturallyaccelerated.forge;

import com.kyroxova.naturallyaccelerated.engine.WeakCanonicalizer;
import com.kyroxova.naturallyaccelerated.platform.ClientOptimizations;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.resources.model.Material;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "naturallyaccelerated", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TextureAliases {
    private static final boolean ENABLED = ClientOptimizations.SHARE_TEXTURE_ALIASES;
    private static final WeakCanonicalizer<Either<Material, String>> POOL = new WeakCanonicalizer<>(1024);

    private TextureAliases() {}

    public static Either<Material, String> share(Either<Material, String> texture) {
        return texture.right().isPresent() ? POOL.canonicalize(texture) : texture;
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        var statistics = POOL.reset();
        if (ClientOptimizations.DIAGNOSTICS) {
            LogUtils.getLogger().info("NaturallyAccelerated texture aliases enabled={}, lookups={}, shared={}",
                    ENABLED, statistics.lookups(), statistics.shared());
        }
    }
}
