package com.kacimiamine.velvety.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("unused")
public class VelvetyGlobalConfig {

    private static YamlConfiguration config;

    private static int version;

    protected static void init(File dir) {
        File configFile = new File(dir, "velvety-global.yml");
        config = new YamlConfiguration();

        if (configFile.exists()) {
            try {
                config.load(configFile);
            } catch (IOException | InvalidConfigurationException e) {
                throw new RuntimeException("Cannot load velvety-global.yml, check for any errors.", e);
            }
        }

        version = getInt("config-version", VelvetyConfig.VERSION);
        set("config-version", VelvetyConfig.VERSION);

        VelvetyConfig.readConfig(VelvetyGlobalConfig.class, null, configFile, config);
    }

    private static void set(String path, Object value) {
        VelvetyConfig.set(config, path, value);
    }

    private static int getInt(String path, int def) {
        return VelvetyConfig.getInt(config, path, def);
    }
}
