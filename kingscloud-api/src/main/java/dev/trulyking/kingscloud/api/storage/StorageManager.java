package dev.trulyking.kingscloud.api.storage;

import java.util.Map;

public interface StorageManager extends AutoCloseable {
    StorageType type();

    DocumentStore documents();

    void connect(StorageType type, Map<String, String> options) throws Exception;

    @Override
    void close() throws Exception;
}

