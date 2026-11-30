package dev.isxander.xso.mixins;

import dev.isxander.xso.XandersSodiumOptions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.embeddedt.embeddium.impl.gui.EmbeddiumVideoOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(Minecraft.class)
public class MinecraftClientMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen modifyScreen(Screen screen) {
        if (XandersSodiumOptions.shouldConvertGui() && screen instanceof EmbeddiumVideoOptionsScreen sodiumOptionsGUI) {
            var accessor = (SodiumOptionsGUIAccessor) sodiumOptionsGUI;
            var target = XandersSodiumOptions.wrapSodiumScreen(sodiumOptionsGUI, accessor.getPages(), accessor.getPrevScreen());

            return target;
        }

        return screen;
    }
}