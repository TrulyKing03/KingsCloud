package dev.trulyking.kingscloud.platform.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.trulyking.kingscloud.api.platform.CloudPlatform;
import dev.trulyking.kingscloud.core.KingsCloudRuntime;
import java.nio.file.Path;
import java.util.logging.Logger;

@Plugin(
        id = "kingscloud",
        name = "KingsCloud",
        version = "1.0.0",
        authors = {"TrulyKing03"},
        description = "KingsCloud platform adapter for Velocity"
)
public final class KingsCloudVelocityPlugin {
    private final ProxyServer proxyServer;
    private final org.slf4j.Logger slf4jLogger;
    private final Path dataDirectory;
    private KingsCloudRuntime runtime;

    @Inject
    public KingsCloudVelocityPlugin(
            ProxyServer proxyServer,
            org.slf4j.Logger slf4jLogger,
            @DataDirectory Path dataDirectory
    ) {
        this.proxyServer = proxyServer;
        this.slf4jLogger = slf4jLogger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onInitialize(ProxyInitializeEvent event) {
        try {
            runtime = new KingsCloudRuntime(
                    CloudPlatform.VELOCITY,
                    dataDirectory,
                    Logger.getLogger("KingsCloud-Velocity")
            );
            runtime.start();

            CommandManager commandManager = proxyServer.getCommandManager();
            commandManager.register(
                    commandManager.metaBuilder("kingscloud")
                            .aliases("kcloud")
                            .plugin(this)
                            .build(),
                    new KingsCloudVelocityCommand(runtime)
            );
        } catch (Exception exception) {
            slf4jLogger.error("Failed to start KingsCloud", exception);
        }
    }

    @Subscribe
    public void onShutdown(ProxyShutdownEvent event) {
        if (runtime != null) {
            try {
                runtime.close();
            } catch (Exception exception) {
                slf4jLogger.warn("Failed to stop KingsCloud cleanly", exception);
            }
        }
    }
}
