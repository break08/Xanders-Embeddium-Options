package dev.isxander.xso.mixins;

import me.jellysquid.mods.sodium.client.gui.options.control.ControlValueFormatter;
import me.jellysquid.mods.sodium.client.gui.options.control.SliderControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SliderControl.class)
public interface SliderControlAccessor {
    @Accessor(remap = false)
    int getMin();

    @Accessor(remap = false)
    int getMax();

    @Accessor(remap = false)
    int getInterval();

    @Accessor(remap = false)
    ControlValueFormatter getMode();
}