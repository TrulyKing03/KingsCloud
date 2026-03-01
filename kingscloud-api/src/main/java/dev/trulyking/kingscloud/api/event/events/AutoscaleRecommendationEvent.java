package dev.trulyking.kingscloud.api.event.events;

import dev.trulyking.kingscloud.api.event.CloudEvent;
import java.time.Instant;

public record AutoscaleRecommendationEvent(
        String group,
        int currentInstances,
        int recommendedInstances,
        String reason,
        Instant occurredAt
) implements CloudEvent {
}

