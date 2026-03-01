package dev.trulyking.kingscloud.platform.bungeecord;

import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.util.List;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;

public final class KingsCloudBungeeCommand extends Command {
    private final KingsCloudRuntime runtime;

    public KingsCloudBungeeCommand(KingsCloudRuntime runtime) {
        super("kingscloud", "kingscloud.admin", "kcloud");
        this.runtime = runtime;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        String raw = args.length == 0 ? "status" : String.join(" ", args);
        List<String> lines = runtime.executeCommand(raw);
        for (String line : lines) {
            sender.sendMessage(TextComponent.fromLegacyText(ChatColor.AQUA + "[KingsCloud] " + ChatColor.GRAY + line));
        }
    }
}
