package dev.trulyking.kingscloud.api.event.events;

import dev.trulyking.kingscloud.api.event.CloudEvent;
import java.time.Instant;

public record ProxyLoadChangedEvent(
        String proxyId,
        int onlinePlayers,
        int maxPlayers,
        Instant occurredAt
) implements CloudEvent {
}

