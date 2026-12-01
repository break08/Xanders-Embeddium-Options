package dev.isxander.xso.mixins;

import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import net.minecraft.client.gui.screens.Screen;
import org.embeddedt.embeddium.gui.EmbeddiumVideoOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(EmbeddiumVideoOptionsScreen.class)
public interface SodiumOptionsGUIAccessor {
    @Accessor(remap = false)
    List<OptionPage> getPages();

    @Accessor(remap = false)
    Screen getPrevScreen();
}