package dev.trulyking.kingscloud.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public final class ConfigLoader {
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory())
            .registerModule(new JavaTimeModule());

    public KingsCloudConfig load(Path configPath) throws IOException {
        if (Files.notExists(configPath)) {
            Files.createDirectories(configPath.getParent());
            try (InputStream in = Objects.requireNonNull(
                    getClass().getClassLoader().getResourceAsStream("default-config.yml"),
                    "default-config.yml is missing from classpath")) {
                Files.copy(in, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        KingsCloudConfig config = YAML.readValue(configPath.toFile(), KingsCloudConfig.class);
        if (config.roots == null || config.roots.isEmpty()) {
            config.roots = new java.util.ArrayList<>();
            config.roots.add(new KingsCloudConfig.ConfiguredRoot());
        }
        return config;
    }
}

