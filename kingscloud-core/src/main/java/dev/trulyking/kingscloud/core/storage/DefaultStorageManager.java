package dev.trulyking.kingscloud.core.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.trulyking.kingscloud.api.storage.DocumentStore;
import dev.trulyking.kingscloud.api.storage.StorageManager;
import dev.trulyking.kingscloud.api.storage.StorageType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DefaultStorageManager implements StorageManager {
    private final Path dataDirectory;
    private final ObjectMapper jsonMapper = new ObjectMapper();
    private StorageType type = StorageType.MEMORY;
    private DocumentStore store = new MemoryDocumentStore();

    public DefaultStorageManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    @Override
    public StorageType type() {
        return type;
    }

    @Override
    public DocumentStore documents() {
        return store;
    }

    @Override
    public synchronized void connect(StorageType type, Map<String, String> options) throws Exception {
        if (options == null) {
            options = Map.of();
        }

        close();
        this.type = type;
        this.store = switch (type) {
            case MONGODB -> new MongoDocumentStore(
                    options.getOrDefault("mongoUri", "mongodb://localhost:27017"),
                    options.getOrDefault("mongoDatabase", "kingscloud")
            );
            case SQL -> new JdbcDocumentStore(createSqlDataSource(options), jsonMapper);
            case SQLITE -> new JdbcDocumentStore(createSqliteDataSource(options), jsonMapper);
            case MEMORY -> new MemoryDocumentStore();
        };
    }

    @Override
    public synchronized void close() throws Exception {
        if (store != null) {
            store.close();
        }
        store = new MemoryDocumentStore();
        type = StorageType.MEMORY;
    }

    private HikariDataSource createSqlDataSource(Map<String, String> options) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(options.getOrDefault("jdbcUrl", ""));
        String username = options.getOrDefault("username", "");
        if (!username.isBlank()) {
            config.setUsername(username);
        }
        String password = options.getOrDefault("password", "");
        if (!password.isBlank()) {
            config.setPassword(password);
        }
        config.setMaximumPoolSize(8);
        config.setPoolName("KingsCloud-SQL");
        return new HikariDataSource(config);
    }

    private HikariDataSource createSqliteDataSource(Map<String, String> options) throws Exception {
        String jdbcUrl = options.getOrDefault("jdbcUrl", "jdbc:sqlite:kingscloud.db");
        if (jdbcUrl.startsWith("jdbc:sqlite:")) {
            String dbFile = jdbcUrl.substring("jdbc:sqlite:".length());
            Path dbPath = Path.of(dbFile);
            if (!dbPath.isAbsolute()) {
                dbPath = dataDirectory.resolve(dbPath);
            }
            Path parent = dbPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            jdbcUrl = "jdbc:sqlite:" + dbPath;
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setMaximumPoolSize(4);
        config.setPoolName("KingsCloud-SQLite");
        return new HikariDataSource(config);
    }
}
