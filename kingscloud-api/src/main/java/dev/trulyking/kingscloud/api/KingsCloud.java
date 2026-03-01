package dev.trulyking.kingscloud.api;

import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.language.LanguageManager;
import dev.trulyking.kingscloud.api.module.ModuleManager;
import dev.trulyking.kingscloud.api.proxy.ProxyManager;
import dev.trulyking.kingscloud.api.root.RootManager;
import dev.trulyking.kingscloud.api.storage.StorageManager;
import dev.trulyking.kingscloud.api.template.TemplateManager;

public interface KingsCloud extends AutoCloseable {
    RootManager roots();

    ModuleManager modules();

    ProxyManager proxies();

    TemplateManager templates();

    LanguageManager languages();

    StorageManager storage();

    CloudEventBus events();

    void reload() throws Exception;

    @Override
    void close() throws Exception;
}

