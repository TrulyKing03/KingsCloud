package dev.trulyking.kingscloud.core.storage;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import dev.trulyking.kingscloud.api.storage.DocumentStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bson.Document;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import com.mongodb.client.model.ReplaceOptions;

public final class MongoDocumentStore implements DocumentStore {
    private final MongoClient client;
    private final MongoDatabase database;

    public MongoDocumentStore(String uri, String databaseName) {
        this.client = MongoClients.create(uri);
        this.database = client.getDatabase(databaseName);
    }

    @Override
    public void upsert(String collection, String key, Map<String, Object> document) {
        MongoCollection<Document> coll = database.getCollection(collection);
        Document wrapped = new Document(document);
        wrapped.put("_key", key);
        coll.replaceOne(eq("_key", key), wrapped, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Map<String, Object>> find(String collection, String key) {
        MongoCollection<Document> coll = database.getCollection(collection);
        Document found = coll.find(eq("_key", key)).first();
        if (found == null) {
            return Optional.empty();
        }
        found.remove("_id");
        found.remove("_key");
        return Optional.of(found);
    }

    @Override
    public List<Map<String, Object>> findAll(String collection) {
        MongoCollection<Document> coll = database.getCollection(collection);
        List<Map<String, Object>> all = new ArrayList<>();
        for (Document document : coll.find()) {
            document.remove("_id");
            document.remove("_key");
            all.add(document);
        }
        return all;
    }

    @Override
    public void delete(String collection, String key) {
        MongoCollection<Document> coll = database.getCollection(collection);
        coll.deleteOne(and(eq("_key", key)));
    }

    @Override
    public void close() {
        client.close();
    }
}
