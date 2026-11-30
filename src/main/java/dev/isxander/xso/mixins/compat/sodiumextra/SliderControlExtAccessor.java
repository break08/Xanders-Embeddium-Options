package dev.isxander.xso.mixins.compat.sodiumextra;

import me.flashyreese.mods.sodiumextra.client.gui.options.control.SliderControlExtended;
import org.embeddedt.embeddium.api.options.control.ControlValueFormatter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(SliderControlExtended.class)
public interface SliderControlExtAccessor {
    @Accessor
    int getMin();

    @Accessor
    int getMax();

    @Accessor
    int getInterval();

    @Accessor
    ControlValueFormatter getMode();
}