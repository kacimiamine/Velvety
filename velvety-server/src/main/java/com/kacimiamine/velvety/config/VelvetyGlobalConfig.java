package com.kacimiamine.velvety.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;

public class VelvetyGlobalConfig extends ConfigPart {

    private static VelvetyGlobalConfig instance;

    public static VelvetyGlobalConfig get() {
        return instance;
    }

    static void init(File dir) {
        File configFile = new File(dir, "velvety-global.yml");
        YamlConfiguration config = new YamlConfiguration();

        try {
            if (configFile.exists()) config.load(configFile);
        } catch (IOException | InvalidConfigurationException e) {
            throw new RuntimeException("Cannot load velvety-global.yml, check for any errors.", e);
        }

        instance = new VelvetyGlobalConfig();
        ConfigPart.loadRoot(instance, config, null);

        try {
            config.save(configFile);
        } catch (IOException e) {
            VelvetyConfig.LOGGER.error("Could not save {}", configFile.getName(), e);
        }
    }

    public Gameplay gameplay = new Gameplay();
    public static class Gameplay extends ConfigPart {

        public Anvil anvil = new Anvil();
        public static class Anvil extends ConfigPart {
            public boolean cumulativeCost = true;
        }
    }

    public Misc misc = new Misc();
    public static class Misc extends ConfigPart {
        public String serverModName = io.papermc.paper.ServerBuildInfo.buildInfo().brandName();
    }
}
