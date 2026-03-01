package dev.trulyking.kingscloud.platform.spigot;

import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class KingsCloudSpigotCommand implements CommandExecutor, TabCompleter {
    private final KingsCloudRuntime runtime;

    public KingsCloudSpigotCommand(KingsCloudRuntime runtime) {
        this.runtime = runtime;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String raw = args.length == 0 ? "status" : String.join(" ", args);
        for (String line : runtime.executeCommand(raw)) {
            sender.sendMessage(ChatColor.AQUA + "[KingsCloud] " + ChatColor.GRAY + line);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("status", "roots", "proxies", "modules", "reload"), args[0]);
        }
        if (args.length == 2 && "modules".equalsIgnoreCase(args[0])) {
            return filter(List.of("list", "load", "unload", "reload"), args[1]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> values, String token) {
        String lower = token.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String value : values) {
            if (value.startsWith(lower)) {
                matches.add(value);
            }
        }
        return matches;
    }
}

