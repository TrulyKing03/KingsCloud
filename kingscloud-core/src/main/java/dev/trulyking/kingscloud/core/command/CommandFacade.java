package dev.trulyking.kingscloud.core.command;

import dev.trulyking.kingscloud.api.KingsCloud;
import dev.trulyking.kingscloud.api.module.ModuleDescriptor;
import dev.trulyking.kingscloud.api.proxy.ProxyNode;
import dev.trulyking.kingscloud.api.root.RootNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class CommandFacade {
    private final KingsCloud cloud;
    private final Runnable reloadAction;
    private final Path modulesDirectory;

    public CommandFacade(KingsCloud cloud, Runnable reloadAction, Path modulesDirectory) {
        this.cloud = cloud;
        this.reloadAction = reloadAction;
        this.modulesDirectory = modulesDirectory;
    }

    public List<String> execute(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of("Usage: /kingscloud <status|roots|proxies|modules|reload>");
        }

        String[] parts = raw.trim().split("\\s+");
        String command = parts[0].toLowerCase(Locale.ROOT);
        return switch (command) {
            case "status" -> status();
            case "roots" -> roots();
            case "proxies" -> proxies();
            case "modules" -> modules(parts);
            case "reload" -> reload();
            default -> List.of("Unknown command. Try: status, roots, proxies, modules, reload");
        };
    }

    private List<String> status() {
        List<String> response = new ArrayList<>();
        response.add("KingsCloud Runtime");
        response.add("Roots: " + cloud.roots().roots().size());
        response.add("Proxies: " + cloud.proxies().proxies().size());
        response.add("Modules: " + cloud.modules().loadedModules().size());
        response.add("Storage: " + cloud.storage().type());
        return response;
    }

    private List<String> roots() {
        List<RootNode> roots = cloud.roots().roots().stream()
                .sorted(Comparator.comparingInt(RootNode::weight))
                .toList();
        if (roots.isEmpty()) {
            return List.of("No roots configured.");
        }

        List<String> lines = new ArrayList<>();
        lines.add("Roots:");
        for (RootNode root : roots) {
            lines.add("- " + root.id() + " " + root.host() + ":" + root.managerPort() + " active=" + root.active() + " weight=" + root.weight());
        }
        return lines;
    }

    private List<String> proxies() {
        List<ProxyNode> proxies = cloud.proxies().proxies().stream()
                .sorted(Comparator.comparing(ProxyNode::id))
                .toList();
        if (proxies.isEmpty()) {
            return List.of("No proxies registered.");
        }

        List<String> lines = new ArrayList<>();
        lines.add("Proxies:");
        for (ProxyNode proxy : proxies) {
            lines.add("- " + proxy.id() + " [" + proxy.group() + "] "
                    + proxy.onlinePlayers() + "/" + proxy.maxPlayers()
                    + " load=" + Math.round(proxy.loadFactor() * 100.0D) + "%"
                    + " ping=" + proxy.latencyMillis() + "ms maintenance=" + proxy.maintenance());
        }
        return lines;
    }

    private List<String> modules(String[] parts) {
        if (parts.length == 1 || "list".equalsIgnoreCase(parts[1])) {
            List<ModuleDescriptor> modules = cloud.modules().loadedModules().stream()
                    .sorted(Comparator.comparing(ModuleDescriptor::id))
                    .toList();
            if (modules.isEmpty()) {
                return List.of("No modules loaded.");
            }
            List<String> lines = new ArrayList<>();
            lines.add("Modules:");
            for (ModuleDescriptor module : modules) {
                lines.add("- " + module.id() + " " + module.version() + " hotReloadable=" + module.hotReloadable());
            }
            return lines;
        }

        if (parts.length >= 3 && "load".equalsIgnoreCase(parts[1])) {
            String jarName = parts[2];
            try {
                ModuleDescriptor descriptor = cloud.modules().load(modulesDirectory.resolve(jarName));
                return List.of("Loaded module: " + descriptor.id() + " " + descriptor.version());
            } catch (Exception exception) {
                return List.of("Failed to load module: " + exception.getMessage());
            }
        }

        if (parts.length >= 3 && "unload".equalsIgnoreCase(parts[1])) {
            String moduleId = parts[2];
            try {
                cloud.modules().unload(moduleId);
                return List.of("Unloaded module: " + moduleId);
            } catch (Exception exception) {
                return List.of("Failed to unload module: " + exception.getMessage());
            }
        }

        if (parts.length >= 3 && "reload".equalsIgnoreCase(parts[1])) {
            String moduleId = parts[2];
            try {
                cloud.modules().reload(moduleId);
                return List.of("Reloaded module: " + moduleId);
            } catch (Exception exception) {
                return List.of("Failed to reload module: " + exception.getMessage());
            }
        }

        return List.of("Usage: modules [list|load <jar>|unload <id>|reload <id>]");
    }

    private List<String> reload() {
        try {
            reloadAction.run();
            return List.of("KingsCloud reloaded.");
        } catch (Exception exception) {
            return List.of("Reload failed: " + exception.getMessage());
        }
    }
}

