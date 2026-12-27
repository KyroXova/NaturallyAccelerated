package com.kyroxova.naturallyaccelerated.platform;

public final class ClientOptimizations {
    public static final boolean SHARE_VARIANT_LOCATIONS =
            Boolean.getBoolean("naturallyaccelerated.shareVariantLocations");
    public static final boolean SHARE_TEXTURE_ALIASES =
            Boolean.getBoolean("naturallyaccelerated.shareTextureAliases");
    public static final boolean COMPACT_TRANSITIONS =
            Boolean.getBoolean("naturallyaccelerated.compactTransitions");
    public static final boolean DIAGNOSTICS = Boolean.getBoolean("naturallyaccelerated.diagnostics");

    private ClientOptimizations() {}
}
