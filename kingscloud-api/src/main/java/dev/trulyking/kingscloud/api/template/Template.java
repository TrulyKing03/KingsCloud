package dev.trulyking.kingscloud.api.template;

import java.nio.file.Path;
import java.time.Instant;

public record Template(
        String name,
        String version,
        Path path,
        Instant createdAt
) {
}

