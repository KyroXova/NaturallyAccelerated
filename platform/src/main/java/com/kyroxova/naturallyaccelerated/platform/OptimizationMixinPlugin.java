package com.kyroxova.naturallyaccelerated.platform;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class OptimizationMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String mixin = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        return switch (mixin) {
            case "VariantDeserializerMixin" -> ClientOptimizations.SHARE_VARIANT_LOCATIONS;
            case "TextureAliasDeserializerMixin" -> ClientOptimizations.SHARE_TEXTURE_ALIASES;
            case "StateTransitionMixin" -> ClientOptimizations.COMPACT_TRANSITIONS && transitionStorageAvailable();
            default -> false;
        };
    }

    protected boolean transitionStorageAvailable() {
        return true;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> ownTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return List.of(); }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
