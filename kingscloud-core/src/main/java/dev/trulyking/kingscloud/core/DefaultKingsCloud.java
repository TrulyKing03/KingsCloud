package dev.trulyking.kingscloud.core;

import dev.trulyking.kingscloud.api.KingsCloud;
import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.language.LanguageManager;
import dev.trulyking.kingscloud.api.module.ModuleManager;
import dev.trulyking.kingscloud.api.proxy.ProxyManager;
import dev.trulyking.kingscloud.api.root.RootManager;
import dev.trulyking.kingscloud.api.storage.StorageManager;
import dev.trulyking.kingscloud.api.template.TemplateManager;
import java.util.Objects;

public final class DefaultKingsCloud implements KingsCloud {
    private final RootManager rootManager;
    private final ModuleManager moduleManager;
    private final ProxyManager proxyManager;
    private final TemplateManager templateManager;
    private final LanguageManager languageManager;
    private final StorageManager storageManager;
    private final CloudEventBus eventBus;
    private final Runnable reloadHandler;
    private final AutoCloseable closeHandler;

    public DefaultKingsCloud(
            RootManager rootManager,
            ModuleManager moduleManager,
            ProxyManager proxyManager,
            TemplateManager templateManager,
            LanguageManager languageManager,
            StorageManager storageManager,
            CloudEventBus eventBus,
            Runnable reloadHandler,
            AutoCloseable closeHandler
    ) {
        this.rootManager = Objects.requireNonNull(rootManager);
        this.moduleManager = Objects.requireNonNull(moduleManager);
        this.proxyManager = Objects.requireNonNull(proxyManager);
        this.templateManager = Objects.requireNonNull(templateManager);
        this.languageManager = Objects.requireNonNull(languageManager);
        this.storageManager = Objects.requireNonNull(storageManager);
        this.eventBus = Objects.requireNonNull(eventBus);
        this.reloadHandler = Objects.requireNonNull(reloadHandler);
        this.closeHandler = Objects.requireNonNull(closeHandler);
    }

    @Override
    public RootManager roots() {
        return rootManager;
    }

    @Override
    public ModuleManager modules() {
        return moduleManager;
    }

    @Override
    public ProxyManager proxies() {
        return proxyManager;
    }

    @Override
    public TemplateManager templates() {
        return templateManager;
    }

    @Override
    public LanguageManager languages() {
        return languageManager;
    }

    @Override
    public StorageManager storage() {
        return storageManager;
    }

    @Override
    public CloudEventBus events() {
        return eventBus;
    }

    @Override
    public void reload() {
        reloadHandler.run();
    }

    @Override
    public void close() throws Exception {
        closeHandler.close();
    }
}

