package dev.trulyking.kingscloud.core.event;

import dev.trulyking.kingscloud.api.event.CloudEvent;
import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.event.CloudEventListener;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SimpleEventBus implements CloudEventBus {
    private final Map<Class<?>, List<CloudEventListener<?>>> listeners = new ConcurrentHashMap<>();

    @Override
    public <T extends CloudEvent> Subscription subscribe(Class<T> type, CloudEventListener<T> listener) {
        listeners.computeIfAbsent(type, ignored -> new CopyOnWriteArrayList<>()).add(listener);
        return () -> unsubscribe(type, listener);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void publish(CloudEvent event) {
        listeners.forEach((type, handlers) -> {
            if (!type.isAssignableFrom(event.getClass())) {
                return;
            }
            for (CloudEventListener<?> handler : handlers) {
                ((CloudEventListener<CloudEvent>) handler).onEvent(event);
            }
        });
    }

    private <T extends CloudEvent> void unsubscribe(Class<T> type, CloudEventListener<T> listener) {
        List<CloudEventListener<?>> handlers = listeners.get(type);
        if (handlers != null) {
            handlers.remove(listener);
        }
    }
}

