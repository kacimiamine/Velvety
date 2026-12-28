package com.kacimiamine.velvety.command;

import com.kacimiamine.velvety.config.VelvetyConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jspecify.annotations.NonNull;
import java.io.File;
import java.util.Collections;
import java.util.List;

public class VelvetyCommand extends Command {

    public VelvetyCommand(String name) {
        super(name);
        this.description = "Velvety related commands";
        this.usageMessage = "/velvety reload";
        this.setPermission("bukkit.command.velvety");
    }

    @Override
    public @NonNull List<String> tabComplete(@NonNull CommandSender sender, @NonNull String alias, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }

    @Override
    public boolean execute(@NonNull CommandSender sender, @NonNull String commandLabel, String @NonNull [] args) {
        if (!testPermission(sender)) return true;

        if (args.length != 1) {
            sender.sendMessage(Component.text("Usage: " + usageMessage, NamedTextColor.RED));
            return false;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            Command.broadcastCommandMessage(sender, Component.text("Please note that this command is not supported and may cause issues", NamedTextColor.RED));
            Command.broadcastCommandMessage(sender, Component.text("If you encounter any issues please use the /stop command to restart your server.", NamedTextColor.RED));

            MinecraftServer console = MinecraftServer.getServer();
            VelvetyConfig.init((File) console.options.valueOf("velvety-settings-directory"));
            for (ServerLevel level : console.getAllLevels()) {
                level.velvetyConfig.init();
            }
            console.server.reloadCount++;

            Command.broadcastCommandMessage(sender, Component.text("Velvety config reload complete.", NamedTextColor.GREEN));
        } else {
            sender.sendMessage(Component.text("Usage: " + usageMessage, NamedTextColor.RED));
            return false;
        }

        return true;
    }
}
