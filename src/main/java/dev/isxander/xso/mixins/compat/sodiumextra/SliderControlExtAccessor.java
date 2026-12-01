package dev.isxander.xso.mixins.compat.sodiumextra;

import me.flashyreese.mods.sodiumextra.client.gui.options.control.SliderControlExtended;
import me.jellysquid.mods.sodium.client.gui.options.control.ControlValueFormatter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(SliderControlExtended.class)
public interface SliderControlExtAccessor {
    @Accessor(remap = false)
    int getMin();

    @Accessor(remap = false)
    int getMax();

    @Accessor(remap = false)
    int getInterval();

    @Accessor(remap = false)
    ControlValueFormatter getMode();
}