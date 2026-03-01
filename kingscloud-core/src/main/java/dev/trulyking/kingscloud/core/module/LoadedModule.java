package dev.trulyking.kingscloud.core.module;

import dev.trulyking.kingscloud.api.module.CloudModule;
import dev.trulyking.kingscloud.api.module.ModuleDescriptor;
import java.net.URLClassLoader;
import java.nio.file.Path;

public record LoadedModule(
        ModuleDescriptor descriptor,
        CloudModule module,
        URLClassLoader classLoader,
        Path sourceJar
) {
}

