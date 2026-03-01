package dev.trulyking.kingscloud.api.storage;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DocumentStore extends AutoCloseable {
    void upsert(String collection, String key, Map<String, Object> document) throws Exception;

    Optional<Map<String, Object>> find(String collection, String key) throws Exception;

    List<Map<String, Object>> findAll(String collection) throws Exception;

    void delete(String collection, String key) throws Exception;

    @Override
    void close() throws Exception;
}

