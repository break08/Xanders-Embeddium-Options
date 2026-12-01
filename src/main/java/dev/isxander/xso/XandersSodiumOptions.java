package dev.isxander.xso;

import dev.isxander.xso.compat.*;
import dev.isxander.xso.config.XsoConfig;
import dev.isxander.xso.mixins.CyclingControlAccessor;
import dev.isxander.xso.mixins.SliderControlAccessor;
import dev.isxander.xso.utils.ClassCapture;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.impl.controller.EnumControllerBuilderImpl;
import me.jellysquid.mods.sodium.client.SodiumClientMod;
import me.jellysquid.mods.sodium.client.data.fingerprint.HashedFingerprint;
import me.jellysquid.mods.sodium.client.gui.SodiumGameOptions;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import me.jellysquid.mods.sodium.client.gui.options.TextProvider;
import me.jellysquid.mods.sodium.client.gui.options.control.CyclingControl;
import me.jellysquid.mods.sodium.client.gui.options.control.SliderControl;
import me.jellysquid.mods.sodium.client.gui.options.control.TickBoxControl;
import me.jellysquid.mods.sodium.client.gui.options.storage.OptionStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.OptionEnum;
import org.embeddedt.embeddium.gui.EmbeddiumVideoOptionsScreen;
import org.embeddedt.embeddium.render.ShaderModBridge;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static me.jellysquid.mods.sodium.client.gui.options.OptionFlag.*;

public class XandersSodiumOptions {
    private static boolean errorOccured = false;

    public static Screen wrapSodiumScreen(EmbeddiumVideoOptionsScreen sodiumOptionsGUI, List<OptionPage> pages, Screen prevScreen) {
        try {
            YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                    .title(Component.translatable("Embeddium Options"));

            AtomicReference<PlaceholderCategory> shaderPackPage = new AtomicReference<>();
            for (OptionPage page : pages) {
                var category = convertCategory(page, sodiumOptionsGUI);

                if (category == null) continue;
                if (category instanceof PlaceholderCategory placeholderCategory) {
                    shaderPackPage.set(placeholderCategory);
                    continue;
                }

                builder.category(category);
            }

            builder.category(XsoConfig.getConfigCategory());

            if (Compat.IRIS && ShaderModBridge.isShaderModPresent()) {
                builder.category(NeOculusCompat.replaceShaderPackPage());
            }

            if (shaderPackPage.get() != null) {
                builder.category(shaderPackPage.get());
            }

            builder.save(() -> {
                Set<OptionStorage<?>> storages = new HashSet<>();
                pages.stream().flatMap(s -> s.getOptions().stream()).forEach(opt -> storages.add(opt.getStorage()));
                storages.forEach(OptionStorage::save);

                XsoConfig.INSTANCE.save();
            });

            var options = SodiumClientMod.options();
            if (!options.notifications.hasSeenDonationPrompt) {
                HashedFingerprint fingerprint = null;

                try {
                    fingerprint = HashedFingerprint.loadFromDisk();
                } catch (Throwable var5) {
                    Throwable t = var5;
                    SodiumClientMod.logger().error("Failed to read the fingerprint from disk", t);
                }

                if (fingerprint != null) {
                    Instant now = Instant.now();
                    Instant threshold = Instant.ofEpochSecond(fingerprint.timestamp()).plus(3L, ChronoUnit.DAYS);
                    if (now.isAfter(threshold)) {
                        options.notifications.hasSeenDonationPrompt = true;
                        try {
                            SodiumGameOptions.writeToDisk(options);
                        } catch (IOException var4) {
                            IOException e = var4;
                            SodiumClientMod.logger().error("Failed to update config file", e);
                        }
                        //return new DonationPrompt(builder.build().generateScreen(prevScreen));
                    }
                }
            }

            return builder.build().generateScreen(prevScreen);
        } catch (Exception e) {
            var exception = new IllegalStateException("Failed to convert Sodium option screen to YACL with XSO!", e);

            if (XsoConfig.INSTANCE.instance().hardCrash) {
                throw exception;
            } else {
                exception.printStackTrace();

                return new AlertScreen(() -> {
                    errorOccured = true;
                    Minecraft.getInstance().setScreen(sodiumOptionsGUI);
                    errorOccured = false;
                }, Component.literal("Xander's Sodium Options failed"), Component.literal("Whilst trying to convert Sodium's GUI to YACL with XSO mod, an error occured which prevented the conversion. This is most likely due to a third-party mod adding its own settings to Sodium's screen. XSO will now display the original GUI.\n\nThe error has been logged to latest.log file."));
            }
        }
    }

    private static boolean isIrisShaderPage(OptionPage page) {
        Component name = page.getName();
        if (name.contains(Component.translatable("options.iris.shaderPackSelection"))) {
            return true;
        }
        return name.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc
                && tc.getKey().equals("options.iris.shaderPackSelection");
    }

    @Nullable
    private static ConfigCategory convertCategory(OptionPage page, EmbeddiumVideoOptionsScreen sodiumOptionsGUI) {
        try {
            if (page.getName().contains(Component.literal("LambDynamicLights"))) {
                return null;
            }

            if (Compat.IRIS && isIrisShaderPage(page)) {
                return null;
            }

            ConfigCategory.Builder categoryBuilder = ConfigCategory.createBuilder()
                    .name(page.getName());

            for (var group : page.getGroups()) {
                categoryBuilder.option(LabelOption.create(Component.empty()));

                for (var option : group.getOptions()) {
                    categoryBuilder.option(convertOption(option));
                }
            }


            /*
            if (Compat.MORE_CULLING)
                MoreCullingCompat.extendMoreCullingPage(sodiumOptionsGUI, page, categoryBuilder);

             */

            return categoryBuilder.build();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to convert Sodium option page named '" + page.getName().getString() + "' to YACL config category.", e);
        }
    }

    private static <T> Option<?> convertOption(me.jellysquid.mods.sodium.client.gui.options.Option<T> sodiumOption) {
        try {
            if (sodiumOption.getName().contains(Component.nullToEmpty("Fullscreen Resolution"))) {
                // Halt debugger so i can step by step
                System.out.println("debug");
            }

            if (!(sodiumOption instanceof ClassCapture<?>)) {
                throw new IllegalStateException("Failed to capture class of sodium option! Likely due to custom Option implementation.");
            }

            MutableComponent descComponent = sodiumOption.getTooltip().copy();

            Option.Builder<T> builder = Option.createBuilder(((ClassCapture<T>) sodiumOption).getCapturedClass())
                    .name(sodiumOption.getName())
                    .flags(convertFlags(sodiumOption))
                    .binding(new SodiumBinding<>(sodiumOption))
                    .available(sodiumOption.isAvailable());

            if (sodiumOption.getImpact() != null) {
                descComponent = descComponent.append("\n").append(Component.translatable("sodium.options.performance_impact_string", sodiumOption.getImpact().getLocalizedName()).withStyle(ChatFormatting.GRAY));
            }

            builder.description(OptionDescription.of(descComponent));

            addController(builder, sodiumOption);

            Option<T> built = builder.build();
            //if (Compat.MORE_CULLING) MoreCullingCompat.addAvailableCheck(built, sodiumOption);
            return built;
        } catch (Exception e) {
            if (XsoConfig.INSTANCE.instance().lenientOptions) {
                System.out.println("Failed: " + sodiumOption.getName().getString());
                e.printStackTrace();
                return ButtonOption.createBuilder()
                        .name(sodiumOption.getName())
                        .description(OptionDescription.of(sodiumOption.getTooltip(), Component.translatable("xso.incompatible.tooltip").withStyle(ChatFormatting.RED)))
                        .available(false)
                        .text(Component.translatable("xso.incompatible.button").withStyle(ChatFormatting.RED))
                        .action((screen, opt) -> {})
                        .build();
            } else {
                throw new IllegalStateException("Failed to convert Sodium option named '" + sodiumOption.getName().getString() + "' to a YACL option!", e);
            }
        }
    }

    // nasty, nasty raw types to make the compiler not commit die
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> void addController(dev.isxander.yacl3.api.Option.Builder<T> yaclOption, me.jellysquid.mods.sodium.client.gui.options.Option<T> sodiumOption) {
        if (sodiumOption.getControl() instanceof TickBoxControl) {
            yaclOption.controller(opt -> (dev.isxander.yacl3.api.controller.ControllerBuilder<T>) TickBoxControllerBuilder.create((Option<Boolean>) opt));
            return;
        }

        if (sodiumOption.getControl() instanceof CyclingControl cyclingControl) {
            var allowedValues = ((CyclingControlAccessor<?>) cyclingControl).getAllowedValues();

            Class<?> arrType = allowedValues.getClass().getComponentType();

            yaclOption.controller(opt -> new EnumControllerBuilderImpl<>((Option) opt).formatValue(value -> {
                if (value instanceof TextProvider ComponentProvider)
                    return ComponentProvider.getLocalizedName();
                if (value instanceof OptionEnum translatableOption)
                    return translatableOption.getCaption();
                return Component.nullToEmpty(((Enum<?>) value).name());
            }).enumClass(arrType));
            return;
        }

        if (sodiumOption.getControl() instanceof SliderControl sliderControl) {
            SliderControlAccessor accessor = (SliderControlAccessor) sliderControl;
            yaclOption.controller(opt -> (dev.isxander.yacl3.api.controller.ControllerBuilder<T>) IntegerSliderControllerBuilder.create((Option<Integer>) opt).step(accessor.getInterval()).range(accessor.getMin(), accessor.getMax()).formatValue(value -> accessor.getMode().format(value)));
            return;
        }

        if (Compat.SODIUM_EXTRA && EmbeddiumExtraCompat.convertControl(yaclOption, sodiumOption)) {
            return;
        }

        throw new IllegalStateException("Unsupported Sodium Controller: " + sodiumOption.getControl().getClass().getName());
    }

    private static <T> List<OptionFlag> convertFlags(me.jellysquid.mods.sodium.client.gui.options.Option<T> sodiumOption) {
        List<OptionFlag> flags = new ArrayList<>();

        if (sodiumOption.getFlags().contains(REQUIRES_RENDERER_RELOAD)) {
            flags.add(OptionFlag.RELOAD_CHUNKS);
        } else if (sodiumOption.getFlags().contains(REQUIRES_RENDERER_UPDATE)) {
            flags.add(OptionFlag.WORLD_RENDER_UPDATE);
        }

        if (sodiumOption.getFlags().contains(REQUIRES_ASSET_RELOAD)) {
            flags.add(OptionFlag.ASSET_RELOAD);
        }

        if (sodiumOption.getFlags().contains(REQUIRES_GAME_RESTART)) {
            flags.add(OptionFlag.GAME_RESTART);
        }

        return flags;
    }

    public static boolean shouldConvertGui() {
        return XsoConfig.INSTANCE.instance().enabled && !errorOccured;
    }
}