package dev.trulyking.kingscloud.core.config;

import java.util.ArrayList;
import java.util.List;

public final class KingsCloudConfig {
    public String nodeId = "manager-1";
    public String defaultLocale = "en_US";
    public Directories directories = new Directories();
    public Storage storage = new Storage();
    public Autoscaling autoscaling = new Autoscaling();
    public Routing routing = new Routing();
    public List<ConfiguredRoot> roots = new ArrayList<>();

    public KingsCloudConfig() {
        if (roots.isEmpty()) {
            roots.add(new ConfiguredRoot());
        }
    }

    public static final class Directories {
        public String modules = "modules";
        public String templates = "templates";
        public String languages = "languages";
    }

    public static final class Storage {
        public String type = "SQLITE";
        public String jdbcUrl = "jdbc:sqlite:kingscloud.db";
        public String username = "";
        public String password = "";
        public String mongoUri = "mongodb://localhost:27017";
        public String mongoDatabase = "kingscloud";
    }

    public static final class Autoscaling {
        public boolean enabled = true;
        public String group = "proxy";
        public int minInstances = 1;
        public int maxInstances = 8;
        public double scaleUpThreshold = 0.82;
        public double scaleDownThreshold = 0.25;
        public int evaluationSeconds = 10;
    }

    public static final class Routing {
        public String strategy = "HYBRID";
    }

    public static final class ConfiguredRoot {
        public String id = "root-1";
        public String host = "127.0.0.1";
        public int managerPort = 19132;
        public int wrapperPort = 19133;
        public int weight = 100;
        public boolean active = true;
    }
}

