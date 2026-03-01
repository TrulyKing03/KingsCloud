package dev.trulyking.kingscloud.core.module;

import dev.trulyking.kingscloud.api.KingsCloud;
import dev.trulyking.kingscloud.api.module.CloudModuleContext;
import java.nio.file.Path;
import java.util.logging.Logger;

public final class DefaultCloudModuleContext implements CloudModuleContext {
    private final KingsCloud cloud;
    private final Logger logger;
    private final Path dataDirectory;

    public DefaultCloudModuleContext(KingsCloud cloud, Logger logger, Path dataDirectory) {
        this.cloud = cloud;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Override
    public KingsCloud cloud() {
        return cloud;
    }

    @Override
    public Logger logger() {
        return logger;
    }

    @Override
    public Path dataDirectory() {
        return dataDirectory;
    }
}

