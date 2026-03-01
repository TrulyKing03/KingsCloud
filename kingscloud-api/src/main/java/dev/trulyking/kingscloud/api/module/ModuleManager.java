package dev.trulyking.kingscloud.api.module;

import java.nio.file.Path;
import java.util.Collection;

public interface ModuleManager {
    Collection<ModuleDescriptor> loadedModules();

    void discover(Path modulesDirectory) throws Exception;

    ModuleDescriptor load(Path moduleJar) throws Exception;

    void unload(String moduleId) throws Exception;

    void reload(String moduleId) throws Exception;
}

