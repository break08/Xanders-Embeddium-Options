package dev.isxander.xso;

import dev.isxander.xso.config.XsoConfig;
import net.neoforged.api.distmarker.Dist;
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
    }
}
