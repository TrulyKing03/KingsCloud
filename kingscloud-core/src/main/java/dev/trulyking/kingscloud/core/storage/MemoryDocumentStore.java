package dev.trulyking.kingscloud.core.storage;

import dev.trulyking.kingscloud.api.storage.DocumentStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class MemoryDocumentStore implements DocumentStore {
    private final Map<String, Map<String, Map<String, Object>>> collections = new ConcurrentHashMap<>();

    @Override
    public void upsert(String collection, String key, Map<String, Object> document) {
        collections
                .computeIfAbsent(collection, ignored -> new ConcurrentHashMap<>())
                .put(key, document);
    }

    @Override
    public Optional<Map<String, Object>> find(String collection, String key) {
        return Optional.ofNullable(collections.getOrDefault(collection, Map.of()).get(key));
    }

    @Override
    public List<Map<String, Object>> findAll(String collection) {
        return new ArrayList<>(collections.getOrDefault(collection, Map.of()).values());
    }

    @Override
    public void delete(String collection, String key) {
        Map<String, Map<String, Object>> coll = collections.get(collection);
        if (coll != null) {
            coll.remove(key);
        }
    }

    @Override
    public void close() {
    }
}

