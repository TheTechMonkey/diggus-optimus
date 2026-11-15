package net.kyrptonaught.diggusmaximus.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class ConfigHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigHelper.class);

    public static void registerConfig() {
        registerConfig(true);
    }

    private static void registerConfig(boolean force) {
        try {
            AutoConfig.register(ModConfig.class, PartitioningSerializer.wrap(Toml4jConfigSerializer::new));
        } catch (Exception ex) {
            LOGGER.warn("Couldn't read config file", ex);
            backup("config_common.toml");
            backup("config_client.toml");
            if (force) {
                LOGGER.warn("Backup and delete it (to *.bak), lets try again");
                registerConfig(false);
            }
        }
    }

    private static void backup(String name) {
        try {
            Path source = getConfigFile(name);
            if (Files.exists(source)) {
                Files.move(source, getConfigFile(name + ".bak"));
            }
        } catch (IOException ioException) {
            LOGGER.warn("Couldn't back up {}", name, ioException);
        }
    }

    private static Path getConfigFile(String name) {
        return Path.of("config", "diggusoptimus", name);
    }

    private static ConfigHolder<ModConfig> holder;

    private static ConfigHolder<ModConfig> getHolder() {
        if (holder == null) {
            holder = AutoConfig.getConfigHolder(ModConfig.class);
            holder.registerSaveListener((holder, config) -> {
                config.update();
                return InteractionResult.SUCCESS;
            });
            holder.registerLoadListener((holder, config) -> {
                config.update();
                return InteractionResult.SUCCESS;
            });
        }
        return holder;
    }

    public static ModConfig getConfig() {
        return getHolder().get();
    }

    public static void save() {
        getHolder().save();
    }
}
