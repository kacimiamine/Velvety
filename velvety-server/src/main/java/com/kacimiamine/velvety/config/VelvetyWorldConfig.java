package com.kacimiamine.velvety.config;

import net.kyori.adventure.key.Key;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("unused")
public class VelvetyWorldConfig {

    private static File WORLDS_CONFIG_DIR;
    private static YamlConfiguration defaultConfig;

    private static int version;

    private final String worldName;
    private File worldConfigFile;
    private final YamlConfiguration worldConfig;

    private VelvetyWorldConfig() {
        this.worldName = "default";
        this.worldConfig = new YamlConfiguration();
    }

    public VelvetyWorldConfig(Key worldKey) {
        this.worldName = worldKey.asString();
        this.worldConfigFile = new File(WORLDS_CONFIG_DIR, "velvety-" + this.worldName.replace(':', '_') + ".yml");
        this.worldConfig = new YamlConfiguration();
        this.init();
    }

    protected static void initDefaultConfig(File dir) {
        WORLDS_CONFIG_DIR = new File(dir, "worlds");
        if (!WORLDS_CONFIG_DIR.exists() && !WORLDS_CONFIG_DIR.mkdirs()) {
            throw new RuntimeException("Cannot create directory " + dir.getName());
        }

        final File defaultConfigFile = new File(dir, "velvety-worlds_defaults.yml");
        defaultConfig = new YamlConfiguration();

        if (defaultConfigFile.exists()) {
            try {
                defaultConfig.load(defaultConfigFile);
            } catch (IOException | InvalidConfigurationException e) {
                throw new RuntimeException("Cannot load velvety-worlds_defaults.yml, check for any errors.", e);
            }
        }

        version = VelvetyConfig.getInt(defaultConfig, "config-version", VelvetyConfig.VERSION);
        VelvetyConfig.set(defaultConfig, "config-version", VelvetyConfig.VERSION);

        VelvetyConfig.readConfig(VelvetyWorldConfig.class, new VelvetyWorldConfig(), defaultConfigFile, defaultConfig);
    }

    public void init() {
        if (this.worldConfigFile.exists()) {
            try {
                this.worldConfig.load(this.worldConfigFile);
            } catch (IOException | InvalidConfigurationException e) {
                throw new RuntimeException("Cannot load" + this.worldConfigFile.getName() + ", check for any errors.", e);
            }
        }

        VelvetyConfig.set(this.worldConfig, "config-version", VelvetyConfig.VERSION);
        VelvetyConfig.readConfig(VelvetyWorldConfig.class, this, this.worldConfigFile, this.worldConfig);
    }

    private void set(String path, Object value) {
        VelvetyConfig.set(defaultConfig, path, value);
        VelvetyConfig.set(this.worldConfig, path, value);
    }

    private int getInt(String path, int def) {
        if (this.worldConfig.isSet(path)) return this.worldConfig.getInt(path);
        return VelvetyConfig.getInt(defaultConfig, path, def);
    }
}
