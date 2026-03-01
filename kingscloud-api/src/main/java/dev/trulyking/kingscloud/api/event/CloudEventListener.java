package dev.trulyking.kingscloud.api.event;

@FunctionalInterface
public interface CloudEventListener<T extends CloudEvent> {
    void onEvent(T event);
}

