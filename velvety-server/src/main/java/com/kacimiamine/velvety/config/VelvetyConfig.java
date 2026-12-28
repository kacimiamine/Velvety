package com.kacimiamine.velvety.config;

import com.kacimiamine.velvety.command.VelvetyCommand;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.bukkit.command.Command;
import java.io.File;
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
}
