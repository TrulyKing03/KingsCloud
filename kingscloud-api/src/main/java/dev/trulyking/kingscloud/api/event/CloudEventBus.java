package dev.trulyking.kingscloud.api.event;

public interface CloudEventBus {
    <T extends CloudEvent> Subscription subscribe(Class<T> type, CloudEventListener<T> listener);

    void publish(CloudEvent event);

    interface Subscription extends AutoCloseable {
        @Override
        void close();
    }
}

