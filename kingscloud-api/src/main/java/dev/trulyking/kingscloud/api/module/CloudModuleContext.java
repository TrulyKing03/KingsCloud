package dev.trulyking.kingscloud.api.module;

import dev.trulyking.kingscloud.api.KingsCloud;
import java.nio.file.Path;
import java.util.logging.Logger;

public interface CloudModuleContext {
    KingsCloud cloud();

    Logger logger();

    Path dataDirectory();
}

