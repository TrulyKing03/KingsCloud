package dev.trulyking.kingscloud.core.module;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.trulyking.kingscloud.api.KingsCloud;
import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.event.events.ModuleState;
import dev.trulyking.kingscloud.api.event.events.ModuleStateChangedEvent;
import dev.trulyking.kingscloud.api.module.CloudModule;
import dev.trulyking.kingscloud.api.module.ModuleDescriptor;
import dev.trulyking.kingscloud.api.module.ModuleManager;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class DefaultModuleManager implements ModuleManager {
    private final Map<String, LoadedModule> loadedModules = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();
    private final Supplier<KingsCloud> cloudSupplier;
    private final CloudEventBus eventBus;
    private final Logger logger;
    private final Path moduleDataDirectory;

    public DefaultModuleManager(
            Supplier<KingsCloud> cloudSupplier,
            CloudEventBus eventBus,
            Logger logger,
            Path moduleDataDirectory
    ) throws Exception {
        this.cloudSupplier = cloudSupplier;
        this.eventBus = eventBus;
        this.logger = logger;
        this.moduleDataDirectory = moduleDataDirectory;
        Files.createDirectories(moduleDataDirectory);
    }

    @Override
    public Collection<ModuleDescriptor> loadedModules() {
        return loadedModules.values().stream().map(LoadedModule::descriptor).toList();
    }

    @Override
    public void discover(Path modulesDirectory) throws Exception {
        Files.createDirectories(modulesDirectory);
        List<Path> jars;
        try (var stream = Files.list(modulesDirectory)) {
            jars = stream
                    .filter(path -> path.getFileName().toString().endsWith(".jar"))
                    .sorted()
                    .toList();
        }
        for (Path jar : jars) {
            try {
                load(jar);
            } catch (Exception exception) {
                logger.log(Level.SEVERE, "Failed to load module from " + jar, exception);
            }
        }
    }

    @Override
    public ModuleDescriptor load(Path moduleJar) throws Exception {
        if (Files.notExists(moduleJar)) {
            throw new IllegalArgumentException("Module jar not found: " + moduleJar);
        }

        ModuleDescriptor descriptor = parseDescriptor(moduleJar);
        validateDescriptor(descriptor);

        if (loadedModules.containsKey(descriptor.id())) {
            throw new IllegalStateException("Module already loaded: " + descriptor.id());
        }

        for (String dependency : descriptor.dependencies()) {
            if (!loadedModules.containsKey(dependency)) {
                throw new IllegalStateException("Missing dependency " + dependency + " for module " + descriptor.id());
            }
        }

        URLClassLoader classLoader = new URLClassLoader(
                new URL[]{moduleJar.toUri().toURL()},
                getClass().getClassLoader()
        );

        Class<?> type = classLoader.loadClass(descriptor.mainClass());
        if (!CloudModule.class.isAssignableFrom(type)) {
            throw new IllegalStateException("Main class does not implement CloudModule: " + descriptor.mainClass());
        }

        CloudModule module = (CloudModule) type.getDeclaredConstructor().newInstance();
        Path dataDir = moduleDataDirectory.resolve(descriptor.id());
        Files.createDirectories(dataDir);
        DefaultCloudModuleContext context = new DefaultCloudModuleContext(
                cloudSupplier.get(),
                Logger.getLogger("KingsCloud-Module-" + descriptor.id()),
                dataDir
        );

        try {
            module.onLoad(context);
            eventBus.publish(new ModuleStateChangedEvent(descriptor.id(), ModuleState.LOADED, "Module loaded", Instant.now()));
            module.onEnable();
            eventBus.publish(new ModuleStateChangedEvent(descriptor.id(), ModuleState.ENABLED, "Module enabled", Instant.now()));
        } catch (Exception exception) {
            eventBus.publish(new ModuleStateChangedEvent(
                    descriptor.id(),
                    ModuleState.FAILED,
                    "Startup failed: " + exception.getMessage(),
                    Instant.now()
            ));
            classLoader.close();
            throw exception;
        }

        loadedModules.put(descriptor.id(), new LoadedModule(descriptor, module, classLoader, moduleJar));
        return descriptor;
    }

    @Override
    public void unload(String moduleId) throws Exception {
        LoadedModule loaded = loadedModules.remove(moduleId);
        if (loaded == null) {
            throw new IllegalArgumentException("Module not loaded: " + moduleId);
        }

        if (!loaded.descriptor().hotReloadable() || !loaded.module().isHotReloadable()) {
            loadedModules.put(moduleId, loaded);
            throw new IllegalStateException("Module is not hot reloadable: " + moduleId);
        }

        try {
            loaded.module().onDisable();
        } finally {
            loaded.classLoader().close();
            eventBus.publish(new ModuleStateChangedEvent(moduleId, ModuleState.DISABLED, "Module unloaded", Instant.now()));
        }
    }

    @Override
    public void reload(String moduleId) throws Exception {
        LoadedModule loaded = loadedModules.get(moduleId);
        if (loaded == null) {
            throw new IllegalArgumentException("Module not loaded: " + moduleId);
        }
        Path jar = loaded.sourceJar();
        unload(moduleId);
        load(jar);
    }

    public void unloadAll() {
        for (String moduleId : List.copyOf(loadedModules.keySet())) {
            LoadedModule loaded = loadedModules.remove(moduleId);
            if (loaded == null) {
                continue;
            }
            try {
                loaded.module().onDisable();
            } catch (Exception exception) {
                logger.log(Level.SEVERE, "Failed to unload module " + moduleId, exception);
            } finally {
                try {
                    loaded.classLoader().close();
                } catch (Exception closeException) {
                    logger.log(Level.WARNING, "Failed to close classloader for module " + moduleId, closeException);
                }
                eventBus.publish(new ModuleStateChangedEvent(moduleId, ModuleState.DISABLED, "Module unloaded", Instant.now()));
            }
        }
    }

    private ModuleDescriptor parseDescriptor(Path moduleJar) throws Exception {
        try (JarFile jarFile = new JarFile(moduleJar.toFile())) {
            JarEntry descriptorEntry = jarFile.getJarEntry("kingscloud-module.json");
            if (descriptorEntry == null) {
                throw new IllegalStateException("Missing kingscloud-module.json in " + moduleJar);
            }
            try (InputStream in = jarFile.getInputStream(descriptorEntry)) {
                ModuleDescriptor descriptor = mapper.readValue(in, ModuleDescriptor.class);
                if (descriptor.dependencies == null) {
                    descriptor.dependencies = List.of();
                }
                return descriptor;
            }
        }
    }

    private static void validateDescriptor(ModuleDescriptor descriptor) {
        Map<String, String> required = new LinkedHashMap<>();
        required.put("id", descriptor.id());
        required.put("name", descriptor.name());
        required.put("version", descriptor.version());
        required.put("mainClass", descriptor.mainClass());

        for (Map.Entry<String, String> entry : required.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalStateException("Missing module descriptor field: " + entry.getKey());
            }
        }

        Objects.requireNonNull(descriptor.dependencies(), "dependencies");
    }
}
