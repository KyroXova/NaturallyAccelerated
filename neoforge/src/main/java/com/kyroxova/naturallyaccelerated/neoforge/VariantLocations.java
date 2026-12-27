package com.kyroxova.naturallyaccelerated.neoforge;

import com.kyroxova.naturallyaccelerated.engine.WeakCanonicalizer;
import com.kyroxova.naturallyaccelerated.platform.ClientOptimizations;
import com.kyroxova.naturallyaccelerated.platform.CompactTransitionTable;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "naturallyaccelerated", value = Dist.CLIENT)
public final class VariantLocations {
    private static final boolean ENABLED = ClientOptimizations.SHARE_VARIANT_LOCATIONS;
    private static final WeakCanonicalizer<ResourceLocation> POOL = new WeakCanonicalizer<>(4096);

    private VariantLocations() {}

    public static ResourceLocation share(ResourceLocation location) {
        if (!ENABLED || location == null || location.getClass() != ResourceLocation.class) {
            return location;
        }
        return POOL.canonicalize(location);
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        var statistics = POOL.reset();
        if (ClientOptimizations.DIAGNOSTICS) {
            LogUtils.getLogger().info("NaturallyAccelerated variant locations enabled={}, lookups={}, shared={}",
                    ENABLED, statistics.lookups(), statistics.shared());
            LogUtils.getLogger().info("NaturallyAccelerated compact transitions enabled={}, definitions={}, states={}",
                    ClientOptimizations.COMPACT_TRANSITIONS, CompactTransitionTable.compactedDefinitions(),
                    CompactTransitionTable.compactedStates());
        }
    }
}
