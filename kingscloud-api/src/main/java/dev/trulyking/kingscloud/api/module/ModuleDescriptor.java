package dev.trulyking.kingscloud.api.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleDescriptor {
    public String id;
    public String name;
    public String version;
    public String mainClass;
    public List<String> dependencies = new ArrayList<>();
    public boolean hotReloadable = true;

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String version() {
        return version;
    }

    public String mainClass() {
        return mainClass;
    }

    public List<String> dependencies() {
        return dependencies;
    }

    public boolean hotReloadable() {
        return hotReloadable;
    }
}

