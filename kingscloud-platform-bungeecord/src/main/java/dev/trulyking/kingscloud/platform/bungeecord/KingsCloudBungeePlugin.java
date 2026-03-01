package dev.trulyking.kingscloud.platform.bungeecord;

import dev.trulyking.kingscloud.api.platform.CloudPlatform;
import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.nio.file.Path;
import java.util.logging.Level;
import net.md_5.bungee.api.plugin.Plugin;

public final class KingsCloudBungeePlugin extends Plugin {
    private KingsCloudRuntime runtime;

    @Override
    public void onEnable() {
        try {
            Path dataDirectory = getDataFolder().toPath();
            runtime = new KingsCloudRuntime(CloudPlatform.BUNGEECORD, dataDirectory, getLogger());
            runtime.start();
            getProxy().getPluginManager().registerCommand(this, new KingsCloudBungeeCommand(runtime));
        } catch (Exception exception) {
            getLogger().log(Level.SEVERE, "Failed to start KingsCloud", exception);
        }
    }

    @Override
    public void onDisable() {
        if (runtime != null) {
            runtime.close();
        }
    }
}

