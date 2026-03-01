package dev.trulyking.kingscloud.api.module;

public interface CloudModule {
    void onLoad(CloudModuleContext context) throws Exception;

    void onEnable() throws Exception;

    void onDisable() throws Exception;

    default boolean isHotReloadable() {
        return true;
    }
}

