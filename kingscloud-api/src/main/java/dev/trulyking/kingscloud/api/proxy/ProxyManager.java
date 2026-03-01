package dev.trulyking.kingscloud.api.proxy;

import java.util.Collection;
import java.util.Optional;

public interface ProxyManager {
    Collection<ProxyNode> proxies();

    Collection<ProxyNode> proxies(String group);

    void register(ProxyNode proxyNode);

    void unregister(String proxyId);

    void updateMetrics(String proxyId, int onlinePlayers, double tps, int latencyMillis);

    void setMaintenance(String proxyId, boolean maintenance);

    Optional<ProxyNode> select(String group, ProxySelectionStrategy strategy);
}

