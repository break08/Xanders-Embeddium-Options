package dev.isxander.xso.compat;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.impl.controller.DropdownStringControllerBuilderImpl;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;

import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLPaths;
import org.embeddedt.embeddium.api.options.structure.OptionPage;
import org.embeddedt.embeddium.impl.gui.EmbeddiumVideoOptionsScreen;

import java.io.IOException;
import java.util.Optional;

public class NeOculusCompat {
    public static Optional<ConfigCategory> replaceShaderPackPage(EmbeddiumVideoOptionsScreen optionsGUI, OptionPage page) {
        if (page.getName().contains(Component.translatable("options.iris.shaderPackSelection"))) {
            var shaderPackList = Option.<String>createBuilder()
                    .name(Component.translatable("options.iris.selectedShaderPack"))
                    .description(OptionDescription.of(Component.translatable("options.iris.selectedShaderPack.description")))
                    .binding(Iris.getIrisConfig().getShaderPackName().orElse("N/A"), () -> Iris.getIrisConfig().getShaderPackName().orElse("N/A"), (val) -> {
                        if (val.equals("N/A")) val = null;
                        Iris.getIrisConfig().setShaderPackName(val);
                        try {
                            Iris.getIrisConfig().save();
                            Iris.reload();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .controller((opt) -> {
                        try {
                            return new DropdownStringControllerBuilderImpl(opt).allowAnyValue(false).values(
                                    Iris.getShaderpacksDirectoryManager().enumerate()
                            );
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .available(Iris.getIrisConfig().areShadersEnabled())
                    .build();

            var enableShaders = Option.<Boolean>createBuilder()
                    .name(Component.translatable("options.iris.enableShaders"))
                    .description(OptionDescription.of(Component.translatable("options.iris.enableShaders.description")))
                    .binding(true, () -> Iris.getIrisConfig().areShadersEnabled(), (val) -> {
                        Iris.getIrisConfig().setShadersEnabled(val);
                        try {
                            Iris.getIrisConfig().save();
                            Iris.reload();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .addListener((option, event) -> {
                        if (event == OptionEventListener.Event.STATE_CHANGE) {
                            shaderPackList.setAvailable(option.pendingValue());
                        }
                    })
                    .controller((opt) -> BooleanControllerBuilder.create(opt).coloured(true).trueFalseFormatter())
                    .build();

            return Optional.of(ConfigCategory.createBuilder()
                    .name(Component.literal("Shader Packs"))
                    .option(ButtonOption.createBuilder()
                            .name(Component.translatable("options.iris.openShaderPackScreen"))
                            .description(OptionDescription.of(Component.translatable("options.iris.openShaderPackScreen.description")))
                            .action((screen, opt) -> Minecraft.getInstance().setScreen(new ShaderPackScreen(screen)))
                            .build())
                    .option(LabelOption.create(Component.empty()))
                    .option(ButtonOption.createBuilder()
                            .name(Component.translatable("options.iris.downloadShaders"))
                            .description(OptionDescription.of(Component.translatable("options.iris.downloadShaders.description")))
                            .action((screen, opt) -> Minecraft.getInstance().setScreen(new ConfirmLinkScreen((bl) -> {
                                if (bl) {
                                    Util.getPlatform().openUri("https://modrinth.com/shaders");
                                }

                                Minecraft.getInstance().setScreen(screen);
                            }, "https://modrinth.com/shaders", true)))
                            .build())
                    .option(ButtonOption.createBuilder()
                            .name(Component.translatable("options.iris.openShaderPackFolder"))
                            .description(OptionDescription.of(Component.translatable("options.iris.openShaderPacksFolder.description")))
                            .action((screen, opt) -> Util.getPlatform().openPath(FMLPaths.GAMEDIR.get().resolve("shaderpacks/")))
                            .build())
                    .option(LabelOption.create(Component.translatable("options.iris.shaderPackOptions")))
                    .option(enableShaders)
                    .option(shaderPackList)
                    .build());
        }

        return Optional.empty();
    }

    public interface ShaderPageHolder {
        OptionPage getShaderPage();
    }
}