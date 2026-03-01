package dev.trulyking.kingscloud.api.event;

import java.time.Instant;

public interface CloudEvent {
    Instant occurredAt();
}

