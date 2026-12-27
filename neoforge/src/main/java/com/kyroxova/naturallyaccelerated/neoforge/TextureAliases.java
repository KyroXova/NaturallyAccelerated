package com.kyroxova.naturallyaccelerated.neoforge;

import com.kyroxova.naturallyaccelerated.engine.WeakCanonicalizer;
import com.kyroxova.naturallyaccelerated.platform.ClientOptimizations;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.resources.model.Material;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "naturallyaccelerated", value = Dist.CLIENT)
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
