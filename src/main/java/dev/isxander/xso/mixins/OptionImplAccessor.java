package dev.isxander.xso.mixins;

import org.embeddedt.embeddium.api.options.structure.OptionBinding;
import org.embeddedt.embeddium.api.options.structure.OptionImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;


@Mixin(OptionImpl.class)
public interface OptionImplAccessor<S, T> {
    @Accessor
    OptionBinding<S, T> getBinding();
}