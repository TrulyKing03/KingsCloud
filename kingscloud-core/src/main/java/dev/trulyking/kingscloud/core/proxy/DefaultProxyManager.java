package dev.trulyking.kingscloud.core.proxy;

import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.event.events.ProxyLoadChangedEvent;
import dev.trulyking.kingscloud.api.proxy.ProxyManager;
import dev.trulyking.kingscloud.api.proxy.ProxyNode;
import dev.trulyking.kingscloud.api.proxy.ProxySelectionStrategy;
import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class DefaultProxyManager implements ProxyManager {
    private final Map<String, ProxyNode> proxies = new ConcurrentHashMap<>();
    private final CloudEventBus eventBus;

    public DefaultProxyManager(CloudEventBus eventBus) {
        this.eventBus = eventBus;
    }

    @Override
    public Collection<ProxyNode> proxies() {
        return proxies.values();
    }

    @Override
    public Collection<ProxyNode> proxies(String group) {
        return proxies.values()
                .stream()
                .filter(proxy -> proxy.group().equalsIgnoreCase(group))
                .collect(Collectors.toList());
    }

    @Override
    public void register(ProxyNode proxyNode) {
        proxies.put(proxyNode.id(), proxyNode);
    }

    @Override
    public void unregister(String proxyId) {
        proxies.remove(proxyId);
    }

    @Override
    public void updateMetrics(String proxyId, int onlinePlayers, double tps, int latencyMillis) {
        ProxyNode proxy = proxies.get(proxyId);
        if (proxy == null) {
            return;
        }
        proxy.updateMetrics(onlinePlayers, tps, latencyMillis);
        eventBus.publish(new ProxyLoadChangedEvent(proxyId, onlinePlayers, proxy.maxPlayers(), Instant.now()));
    }

    @Override
    public void setMaintenance(String proxyId, boolean maintenance) {
        ProxyNode proxy = proxies.get(proxyId);
        if (proxy != null) {
            proxy.setMaintenance(maintenance);
        }
    }

    @Override
    public Optional<ProxyNode> select(String group, ProxySelectionStrategy strategy) {
        Comparator<ProxyNode> comparator = switch (strategy) {
            case LOWEST_LATENCY -> Comparator
                    .comparingInt(ProxyNode::latencyMillis)
                    .thenComparingDouble(ProxyNode::loadFactor);
            case HYBRID -> Comparator
                    .comparingDouble((ProxyNode node) -> node.loadFactor() * 0.75D + (node.latencyMillis() / 500.0D) * 0.25D)
                    .thenComparingInt(ProxyNode::latencyMillis);
            case LOWEST_LOAD -> Comparator.comparingDouble(ProxyNode::loadFactor);
        };

        return proxies(group)
                .stream()
                .filter(ProxyNode::joinable)
                .min(comparator);
    }
}

