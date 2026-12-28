package com.kacimiamine.velvety.config;

import net.kyori.adventure.key.Key;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;

public class VelvetyWorldConfig extends ConfigPart {

    private static File WORLDS_CONFIG_DIR;
    private static YamlConfiguration defaultConfig;

    private final String worldName;
    private File worldConfigFile;
    private final YamlConfiguration worldConfig;

    private VelvetyWorldConfig() {
        this.worldName = "default";
        this.worldConfig = new YamlConfiguration();
    }

    public VelvetyWorldConfig(Key worldKey) {
        this.worldName = worldKey.asString();
        this.worldConfigFile = new File(WORLDS_CONFIG_DIR, this.worldName.replace(":", "/") + "/velvety-world.yml");
        this.worldConfig = new YamlConfiguration();
        this.init();
    }

    protected static void initDefaultConfig(File dir) {
        WORLDS_CONFIG_DIR = new File( "world/dimensions");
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

        ConfigPart.loadRoot(new VelvetyWorldConfig(), defaultConfig, null);
        try {
            defaultConfig.save(defaultConfigFile);
        } catch (IOException ex) {
            VelvetyConfig.LOGGER.error("Could not save {}", defaultConfigFile.getName(), ex);
        }
    }

    public void init() {
        if (this.worldConfigFile.exists()) {
            try {
                this.worldConfig.load(this.worldConfigFile);
            } catch (IOException | InvalidConfigurationException e) {
                throw new RuntimeException("Cannot load" + this.worldConfigFile.getName() + ", check for any errors.", e);
            }
        }

        ConfigPart.loadRoot(this, this.worldConfig, defaultConfig);
        try {
            this.worldConfig.save(this.worldConfigFile);
        } catch (IOException ex) {
            VelvetyConfig.LOGGER.error("Could not save {}", this.worldConfigFile.getName(), ex);
        }
    }

    public Blocks blocks = new Blocks();
    public static class Blocks extends ConfigPart {

        public Leaves leaves = new Leaves();
        public static class Leaves extends ConfigPart {
            public boolean instantDecay = false;
        }
    }
}
