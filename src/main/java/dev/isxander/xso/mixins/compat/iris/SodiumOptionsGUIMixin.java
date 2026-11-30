package dev.isxander.xso.mixins.compat.iris;


import dev.isxander.xso.compat.NeOculusCompat;
import org.embeddedt.embeddium.api.options.structure.OptionPage;
import org.embeddedt.embeddium.impl.gui.EmbeddiumVideoOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(value = EmbeddiumVideoOptionsScreen.class, priority = 2000)
public class SodiumOptionsGUIMixin implements NeOculusCompat.ShaderPageHolder {
    @Unique
    private OptionPage shaderPacks;

    public SodiumOptionsGUIMixin(OptionPage shaderPacks) {
        this.shaderPacks = shaderPacks;
    }

    @Override
    public OptionPage getShaderPage() {
        return shaderPacks;
    }
}