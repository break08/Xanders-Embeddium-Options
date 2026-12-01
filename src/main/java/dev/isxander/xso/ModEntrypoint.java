package dev.isxander.xso;

import dev.isxander.xso.config.XsoConfig;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(value = ModEntrypoint.MODID, dist = Dist.CLIENT)
public class ModEntrypoint {

    public static final String MODID = "xanders_sodium_options";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ModEntrypoint(IEventBus modEventBus, ModContainer modContainer) {
        XsoConfig.INSTANCE.load();
        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> YetAnotherConfigLib.createBuilder()
                        .title(Component.translatable("xso.title"))
                        .category(XsoConfig.getConfigCategory())
                        .save(XsoConfig.INSTANCE::save)
                        .build().generateScreen(parent));
    }
}
