package dev.trulyking.kingscloud.api.proxy;

public final class ProxyNode {
    private final String id;
    private final String group;
    private final String host;
    private final int port;
    private final int maxPlayers;
    private volatile int onlinePlayers;
    private volatile double tps;
    private volatile int latencyMillis;
    private volatile boolean maintenance;

    public ProxyNode(String id, String group, String host, int port, int maxPlayers) {
        this.id = id;
        this.group = group;
        this.host = host;
        this.port = port;
        this.maxPlayers = maxPlayers;
        this.onlinePlayers = 0;
        this.tps = 20.0D;
        this.latencyMillis = 0;
        this.maintenance = false;
    }

    public String id() {
        return id;
    }

    public String group() {
        return group;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    public int maxPlayers() {
        return maxPlayers;
    }

    public int onlinePlayers() {
        return onlinePlayers;
    }

    public double tps() {
        return tps;
    }

    public int latencyMillis() {
        return latencyMillis;
    }

    public boolean maintenance() {
        return maintenance;
    }

    public void updateMetrics(int onlinePlayers, double tps, int latencyMillis) {
        this.onlinePlayers = onlinePlayers;
        this.tps = tps;
        this.latencyMillis = latencyMillis;
    }

    public void setMaintenance(boolean maintenance) {
        this.maintenance = maintenance;
    }

    public boolean joinable() {
        return !maintenance && onlinePlayers < maxPlayers;
    }

    public double loadFactor() {
        if (maxPlayers <= 0) {
            return 1.0D;
        }
        return onlinePlayers / (double) maxPlayers;
    }
}

