package dev.trulyking.kingscloud.api.event.events;

import dev.trulyking.kingscloud.api.event.CloudEvent;
import java.time.Instant;

public record ModuleStateChangedEvent(
        String moduleId,
        ModuleState state,
        String message,
        Instant occurredAt
) implements CloudEvent {
}

