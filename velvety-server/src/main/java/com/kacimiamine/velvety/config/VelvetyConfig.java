package com.kacimiamine.velvety.config;

import com.kacimiamine.velvety.command.VelvetyCommand;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.bukkit.command.Command;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public class VelvetyConfig {

    protected static final ComponentLogger LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());

    public static final String CONFIG_DIR = "velvety";

    private static Map<String, Command> commands;

    protected static final int VERSION = 1;

    public static void init(File dir) {
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("Cannot create directory " + dir.getName());
        }

        commands = new HashMap<>();
        commands.put("velvety", new VelvetyCommand("velvety"));

        VelvetyGlobalConfig.init(dir);
        VelvetyWorldConfig.initDefaultConfig(dir);
    }

    public static void registerCommands() {
        commands.forEach((name, command) ->
            MinecraftServer.getServer().server.getCommandMap().register(name, "Velvety", command));
    }

    protected static void readConfig(Class<?> clazz, Object instance, File configFile, YamlConfiguration configuration) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (Modifier.isPrivate(method.getModifiers())) {
                if (method.getParameterTypes().length == 0 && method.getReturnType() == Void.TYPE) {
                    try {
                        method.setAccessible(true);
                        method.invoke(instance);
                    } catch (InvocationTargetException ex) {
                        throw new RuntimeException(ex.getCause());
                    } catch (Exception ex) {
                        LOGGER.error("Error invoking {}", method, ex);
                    }
                }
            }
        }

        try {
            configuration.save(configFile);
        } catch (IOException ex) {
            LOGGER.error("Could not save {}", configFile.getName(), ex);
        }
    }

    protected static void set(YamlConfiguration configuration, String path, Object value) {
        configuration.set(path, value);
    }

    protected static int getInt(YamlConfiguration configuration, String path, int def) {
        if (configuration.isSet(path)) return configuration.getInt(path);
        set(configuration, path, def);
        return def;
    }
}
