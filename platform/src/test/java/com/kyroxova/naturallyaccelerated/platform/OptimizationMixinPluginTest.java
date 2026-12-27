package com.kyroxova.naturallyaccelerated.platform;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class OptimizationMixinPluginTest {
    @Test
    void appliesOnlyTheSelectedOptimizationHooks() {
        var plugin = new OptimizationMixinPlugin();
        for (String loader : new String[] {"forge", "neoforge"}) {
            String packageName = "com.kyroxova.naturallyaccelerated." + loader + ".mixin.";
            assertEquals(Boolean.getBoolean("expectedVariantMixin"),
                    plugin.shouldApplyMixin("variant", packageName + "VariantDeserializerMixin"));
            assertEquals(Boolean.getBoolean("expectedTextureMixin"),
                    plugin.shouldApplyMixin("blockModel", packageName + "TextureAliasDeserializerMixin"));
            assertFalse(plugin.shouldApplyMixin("other", packageName + "UnknownMixin"));
        }
    }
}
