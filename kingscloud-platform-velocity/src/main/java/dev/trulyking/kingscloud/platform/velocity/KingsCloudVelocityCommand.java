package dev.trulyking.kingscloud.platform.velocity;

import com.velocitypowered.api.command.SimpleCommand;
import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.util.List;
import net.kyori.adventure.text.Component;

public final class KingsCloudVelocityCommand implements SimpleCommand {
    private final KingsCloudRuntime runtime;

    public KingsCloudVelocityCommand(KingsCloudRuntime runtime) {
        this.runtime = runtime;
    }

    @Override
    public void execute(Invocation invocation) {
        String[] args = invocation.arguments();
        String raw = args.length == 0 ? "status" : String.join(" ", args);
        List<String> lines = runtime.executeCommand(raw);
        for (String line : lines) {
            invocation.source().sendMessage(Component.text("[KingsCloud] " + line));
        }
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();
        if (args.length <= 1) {
            return List.of("status", "roots", "proxies", "modules", "reload");
        }
        if (args.length == 2 && "modules".equalsIgnoreCase(args[0])) {
            return List.of("list", "load", "unload", "reload");
        }
        return List.of();
    }
}
