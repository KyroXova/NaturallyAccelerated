package com.kyroxova.naturallyaccelerated.neoforge.mixin;

import com.google.common.collect.Table;
import com.kyroxova.naturallyaccelerated.platform.CompactTransitionTable;
import java.util.Map;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StateHolder.class)
abstract class StateTransitionMixin<S> {
    @Shadow
    private Table<Property<?>, Comparable<?>, S> neighbours;

    @Inject(method = "populateNeighbours", at = @At("HEAD"), cancellable = true)
    private void naturallyacceleratedCompactTransitions(
            Map<Map<Property<?>, Comparable<?>>, S> states, CallbackInfo callback) {
        if (neighbours != null) {
            return;
        }
        StateHolder<?, ?> state = (StateHolder<?, ?>) (Object) this;
        var compact = CompactTransitionTable.create(states, state.getValues(), state);
        if (compact != null) {
            neighbours = compact;
            callback.cancel();
        }
    }
}
