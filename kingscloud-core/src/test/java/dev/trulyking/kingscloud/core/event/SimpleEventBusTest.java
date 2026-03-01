package dev.trulyking.kingscloud.core.event;

import dev.trulyking.kingscloud.api.event.CloudEvent;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SimpleEventBusTest {
    @Test
    void shouldDispatchEventsToSubscribers() {
        SimpleEventBus bus = new SimpleEventBus();
        AtomicBoolean invoked = new AtomicBoolean(false);

        bus.subscribe(TestEvent.class, event -> invoked.set(true));
        bus.publish(new TestEvent(Instant.now()));

        Assertions.assertTrue(invoked.get(), "Subscriber should be invoked");
    }

    private record TestEvent(Instant occurredAt) implements CloudEvent {
    }
}

