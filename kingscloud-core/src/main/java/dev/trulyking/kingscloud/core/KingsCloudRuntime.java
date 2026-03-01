package dev.trulyking.kingscloud.core;

import dev.trulyking.kingscloud.api.KingsCloud;
import dev.trulyking.kingscloud.api.platform.CloudPlatform;
import dev.trulyking.kingscloud.api.proxy.ProxySelectionStrategy;
import dev.trulyking.kingscloud.api.root.RootNode;
import dev.trulyking.kingscloud.api.storage.StorageType;
import dev.trulyking.kingscloud.core.autoscale.AutoscalerService;
import dev.trulyking.kingscloud.core.command.CommandFacade;
import dev.trulyking.kingscloud.core.config.ConfigLoader;
import dev.trulyking.kingscloud.core.config.KingsCloudConfig;
import dev.trulyking.kingscloud.core.event.SimpleEventBus;
import dev.trulyking.kingscloud.core.language.YamlLanguageManager;
import dev.trulyking.kingscloud.core.module.DefaultModuleManager;
import dev.trulyking.kingscloud.core.proxy.DefaultProxyManager;
import dev.trulyking.kingscloud.core.root.DefaultRootManager;
import dev.trulyking.kingscloud.core.storage.DefaultStorageManager;
import dev.trulyking.kingscloud.core.template.FileTemplateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class KingsCloudRuntime implements AutoCloseable {
    private final CloudPlatform platform;
    private final Path dataDirectory;
    private final Logger logger;

    private KingsCloudConfig config;
    private KingsCloud cloud;
    private DefaultModuleManager moduleManager;
    private AutoscalerService autoscalerService;
    private CommandFacade commandFacade;
    private Path modulesDirectory;
    private volatile boolean started;

    public KingsCloudRuntime(CloudPlatform platform, Path dataDirectory, Logger logger) {
        this.platform = platform;
        this.dataDirectory = dataDirectory;
        this.logger = logger;
    }

    public synchronized void start() throws Exception {
        if (started) {
            return;
        }
        bootstrap();
        started = true;
        logger.info("KingsCloud started on " + platform);
    }

    public synchronized void reload() {
        if (!started) {
            return;
        }
        try {
            shutdown(false);
            bootstrap();
            logger.info("KingsCloud reloaded.");
        } catch (Exception exception) {
            started = false;
            logger.log(Level.SEVERE, "Reload failed", exception);
            throw new RuntimeException(exception);
        }
    }

    public List<String> executeCommand(String rawCommand) {
        if (!started || commandFacade == null) {
            return List.of("KingsCloud is not started.");
        }
        return commandFacade.execute(rawCommand);
    }

    public KingsCloud cloud() {
        return cloud;
    }

    @Override
    public synchronized void close() {
        shutdown(true);
    }

    private void bootstrap() throws Exception {
        Files.createDirectories(dataDirectory);

        config = new ConfigLoader().load(dataDirectory.resolve("config.yml"));
        modulesDirectory = dataDirectory.resolve(config.directories.modules);
        Path templateDirectory = dataDirectory.resolve(config.directories.templates);
        Path languageDirectory = dataDirectory.resolve(config.directories.languages);

        Files.createDirectories(modulesDirectory);
        Files.createDirectories(templateDirectory);
        Files.createDirectories(languageDirectory);

        ensureDefaultLanguage(languageDirectory, config.defaultLocale);

        SimpleEventBus eventBus = new SimpleEventBus();
        DefaultRootManager rootManager = new DefaultRootManager();
        for (KingsCloudConfig.ConfiguredRoot configuredRoot : config.roots) {
            rootManager.upsert(new RootNode(
                    configuredRoot.id,
                    configuredRoot.host,
                    configuredRoot.managerPort,
                    configuredRoot.wrapperPort,
                    configuredRoot.weight,
                    configuredRoot.active
            ));
        }

        DefaultProxyManager proxyManager = new DefaultProxyManager(eventBus);
        DefaultStorageManager storageManager = new DefaultStorageManager(dataDirectory);
        storageManager.connect(resolveStorageType(config.storage.type), storageOptions(config));
        FileTemplateManager templateManager = new FileTemplateManager(templateDirectory);
        YamlLanguageManager languageManager = new YamlLanguageManager(config.defaultLocale);
        languageManager.loadAll(languageDirectory);

        moduleManager = new DefaultModuleManager(
                () -> cloud,
                eventBus,
                logger,
                modulesDirectory.resolve("data")
        );

        cloud = new DefaultKingsCloud(
                rootManager,
                moduleManager,
                proxyManager,
                templateManager,
                languageManager,
                storageManager,
                eventBus,
                this::reload,
                storageManager
        );

        autoscalerService = new AutoscalerService(proxyManager, eventBus, logger, config.autoscaling);
        autoscalerService.start();

        commandFacade = new CommandFacade(cloud, this::reload, modulesDirectory);
        moduleManager.discover(modulesDirectory);

        logger.info("Routing strategy: " + config.routing.strategy + ", default locale: " + config.defaultLocale
                + ", best root: " + rootManager.selectForService().map(RootNode::id).orElse("none")
                + ", default proxy strategy: " + resolveProxySelection(config.routing.strategy));
    }

    private void shutdown(boolean fullStop) {
        try {
            if (autoscalerService != null) {
                autoscalerService.close();
            }
        } catch (Exception exception) {
            logger.log(Level.WARNING, "Failed to stop autoscaler cleanly", exception);
        }

        try {
            if (moduleManager != null) {
                moduleManager.unloadAll();
            }
        } catch (Exception exception) {
            logger.log(Level.WARNING, "Failed to unload modules cleanly", exception);
        }

        try {
            if (cloud != null) {
                cloud.close();
            }
        } catch (Exception exception) {
            logger.log(Level.WARNING, "Failed to close KingsCloud cleanly", exception);
        }

        if (fullStop) {
            started = false;
            logger.info("KingsCloud stopped.");
        }
    }

    private void ensureDefaultLanguage(Path languageDirectory, String locale) throws IOException {
        Path localeFile = languageDirectory.resolve(locale + ".yml");
        if (Files.exists(localeFile)) {
            return;
        }
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("lang/" + locale + ".yml")) {
            if (in == null) {
                Files.writeString(localeFile, "messages:\n  startup: \"KingsCloud ready\"");
                return;
            }
            Files.copy(in, localeFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static StorageType resolveStorageType(String value) {
        if (value == null) {
            return StorageType.MEMORY;
        }
        try {
            return StorageType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return StorageType.MEMORY;
        }
    }

    private static Map<String, String> storageOptions(KingsCloudConfig config) {
        Map<String, String> options = new HashMap<>();
        options.put("jdbcUrl", config.storage.jdbcUrl);
        options.put("username", config.storage.username);
        options.put("password", config.storage.password);
        options.put("mongoUri", config.storage.mongoUri);
        options.put("mongoDatabase", config.storage.mongoDatabase);
        return options;
    }

    private static ProxySelectionStrategy resolveProxySelection(String strategy) {
        if (strategy == null) {
            return ProxySelectionStrategy.HYBRID;
        }
        try {
            return ProxySelectionStrategy.valueOf(strategy.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return ProxySelectionStrategy.HYBRID;
        }
    }
}
