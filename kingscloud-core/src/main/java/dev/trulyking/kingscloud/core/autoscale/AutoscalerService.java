package dev.trulyking.kingscloud.core.autoscale;

import dev.trulyking.kingscloud.api.event.CloudEventBus;
import dev.trulyking.kingscloud.api.event.events.AutoscaleRecommendationEvent;
import dev.trulyking.kingscloud.api.proxy.ProxyManager;
import dev.trulyking.kingscloud.api.proxy.ProxyNode;
import dev.trulyking.kingscloud.core.config.KingsCloudConfig;
import java.time.Instant;
import java.util.Collection;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public final class AutoscalerService implements AutoCloseable {
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(
            runnable -> new Thread(runnable, "KingsCloud-Autoscaler")
    );
    private final ProxyManager proxyManager;
    private final CloudEventBus eventBus;
    private final Logger logger;
    private final KingsCloudConfig.Autoscaling config;
    private volatile boolean started;

    public AutoscalerService(
            ProxyManager proxyManager,
            CloudEventBus eventBus,
            Logger logger,
            KingsCloudConfig.Autoscaling config
    ) {
        this.proxyManager = proxyManager;
        this.eventBus = eventBus;
        this.logger = logger;
        this.config = config;
    }

    public void start() {
        if (!config.enabled || started) {
            return;
        }
        started = true;
        long seconds = Math.max(5, config.evaluationSeconds);
        scheduler.scheduleAtFixedRate(this::evaluate, seconds, seconds, TimeUnit.SECONDS);
        logger.info("Autoscaler started for group '" + config.group + "'");
    }

    public void evaluate() {
        try {
            Collection<ProxyNode> proxies = proxyManager.proxies(config.group);
            int count = proxies.size();
            if (count == 0) {
                return;
            }

            double averageLoad = proxies.stream().mapToDouble(ProxyNode::loadFactor).average().orElse(0.0D);
            if (averageLoad >= config.scaleUpThreshold && count < config.maxInstances) {
                int recommended = Math.min(config.maxInstances, count + 1);
                publish(count, recommended, "Average load " + Math.round(averageLoad * 100.0D) + "% >= scale-up threshold");
                return;
            }

            if (averageLoad <= config.scaleDownThreshold && count > config.minInstances) {
                int recommended = Math.max(config.minInstances, count - 1);
                publish(count, recommended, "Average load " + Math.round(averageLoad * 100.0D) + "% <= scale-down threshold");
            }
        } catch (Exception exception) {
            logger.warning("Autoscaler evaluation failed: " + exception.getMessage());
        }
    }

    private void publish(int current, int recommended, String reason) {
        eventBus.publish(new AutoscaleRecommendationEvent(config.group, current, recommended, reason, Instant.now()));
        logger.info("Autoscaler recommendation for group '" + config.group + "': " + current + " -> " + recommended + " (" + reason + ")");
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
        started = false;
    }
}

