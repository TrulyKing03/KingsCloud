package dev.trulyking.kingscloud.platform.spigot;

import dev.trulyking.kingscloud.api.platform.CloudPlatform;
import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class KingsCloudSpigotPlugin extends JavaPlugin {
    private KingsCloudRuntime runtime;

    @Override
    public void onEnable() {
        try {
            runtime = new KingsCloudRuntime(CloudPlatform.SPIGOT, getDataFolder().toPath(), getLogger());
            runtime.start();
            PluginCommand command = getCommand("kingscloud");
            if (command != null) {
                KingsCloudSpigotCommand executor = new KingsCloudSpigotCommand(runtime);
                command.setExecutor(executor);
                command.setTabCompleter(executor);
            }
        } catch (Exception exception) {
            getLogger().log(Level.SEVERE, "Failed to start KingsCloud", exception);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (runtime != null) {
            runtime.close();
        }
    }
}

