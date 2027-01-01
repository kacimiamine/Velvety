package com.kacimiamine.velvety.config;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.TriState;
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

        public Chest chest = new Chest();
        public static class Chest extends ConfigPart {
            public boolean canAlwaysOpen = false;
        }

        public EnderChest enderChest = new EnderChest();
        public static class EnderChest extends ConfigPart {
            public boolean canAlwaysOpen = false;
        }

        public Leaves leaves = new Leaves();
        public static class Leaves extends ConfigPart {
            public boolean instantDecay = false;
        }

        public ShulkerBox shulkerBox = new ShulkerBox();
        public static class ShulkerBox extends ConfigPart {
            public boolean canAlwaysOpen = false;
        }
    }

    public Gameplay gameplay = new Gameplay();
    public static class Gameplay extends ConfigPart {

        public EyeOfEnder eyeOfEnder = new EyeOfEnder();
        public static class EyeOfEnder extends ConfigPart {
            public double surviveAfterDeathChance = 0.8D;
        }
    }

    public Mobs mobs = new Mobs();
    public static class Mobs extends ConfigPart {

        public Bogged bogged = new Bogged();
        public static class Bogged extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Breeze breeze = new Breeze();
        public static class Breeze extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public CamelHusk camelHusk = new CamelHusk();
        public static class CamelHusk extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public CaveSpider caveSpider = new CaveSpider();
        public static class CaveSpider extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Creeper creeper = new Creeper();
        public static class Creeper extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Drowned drowned = new Drowned();
        public static class Drowned extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public ElderGuardian elderGuardian = new ElderGuardian();
        public static class ElderGuardian extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Endermite endermite = new Endermite();
        public static class Endermite extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Frostbite frostbite = new Frostbite();
        public static class Frostbite extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Guardian guardian = new Guardian();
        public static class Guardian extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Husk husk = new Husk();
        public static class Husk extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Parched parched = new Parched();
        public static class Parched extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Phantom phantom = new Phantom();
        public static class Phantom extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Sheep sheep = new Sheep();
        public static class Sheep extends ConfigPart {
            public double jebSpawnChance = 0.0D;
        }

        public Silverfish silverfish = new Silverfish();
        public static class Silverfish extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Skeleton skeleton = new Skeleton();
        public static class Skeleton extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public SkeletonHorse skeletonHorse = new SkeletonHorse();
        public static class SkeletonHorse extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Slime slime = new Slime();
        public static class Slime extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public SnowGolem snowGolem = new SnowGolem();
        public static class SnowGolem extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Spider spider = new Spider();
        public static class Spider extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Stray stray = new Stray();
        public static class Stray extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public SulfurCube sulfurCube = new SulfurCube();
        public static class SulfurCube extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Vex vex = new Vex();
        public static class Vex extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Witch witch = new Witch();
        public static class Witch extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public Zombie zombie = new Zombie();
        public static class Zombie extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public ZombieHorse zombieHorse = new ZombieHorse();
        public static class ZombieHorse extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public ZombieNautilus zombieNautilus = new ZombieNautilus();
        public static class ZombieNautilus extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }

        public ZombieVillager zombieVillager = new ZombieVillager();
        public static class ZombieVillager extends ConfigPart {
            public TriState burnsInDaylightOverride = TriState.NOT_SET;
        }
    }

    public Player player = new Player();
    public static class Player extends ConfigPart {

        public boolean dropFullExperienceOnDeath = false;

        public OneHitKillCreative oneHitKillCreative = new OneHitKillCreative();
        public static class OneHitKillCreative extends ConfigPart {
            public boolean enabled = false;
            public boolean usePermission = true;
        }
    }
}
