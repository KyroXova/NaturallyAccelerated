package com.kyroxova.naturallyaccelerated.neoforge;

import com.kyroxova.naturallyaccelerated.platform.OptimizationMixinPlugin;
import net.neoforged.fml.loading.LoadingModList;

public final class LoaderOptimizationPlugin extends OptimizationMixinPlugin {
    @Override
    protected boolean transitionStorageAvailable() {
        LoadingModList mods = LoadingModList.get();
        return mods != null && mods.getModFileById("ferritecore") == null;
    }
}
