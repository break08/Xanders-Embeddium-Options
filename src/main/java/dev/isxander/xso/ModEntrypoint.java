package dev.isxander.xso;

import dev.isxander.xso.config.XsoConfig;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;


@Mod(value = ModEntrypoint.MODID)
public class ModEntrypoint {
    public static final String MODID = "xanders_sodium_options";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ModEntrypoint(FMLJavaModLoadingContext context) {
        XsoConfig.INSTANCE.load();
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, parent) -> YetAnotherConfigLib.createBuilder()
                        .title(Component.translatable("xso.title"))
                        .category(XsoConfig.getConfigCategory())
                        .save(XsoConfig.INSTANCE::save)
                        .build().generateScreen(parent)));
    }
}
