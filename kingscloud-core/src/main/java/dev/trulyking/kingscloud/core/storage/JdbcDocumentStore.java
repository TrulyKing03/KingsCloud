package dev.trulyking.kingscloud.core.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import dev.trulyking.kingscloud.api.storage.DocumentStore;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;

public final class JdbcDocumentStore implements DocumentStore {
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final DataSource dataSource;
    private final ObjectMapper mapper;

    public JdbcDocumentStore(DataSource dataSource, ObjectMapper mapper) throws Exception {
        this.dataSource = dataSource;
        this.mapper = mapper;
        ensureTable();
    }

    @Override
    public void upsert(String collection, String key, Map<String, Object> document) throws Exception {
        String json = mapper.writeValueAsString(document);
        String updateSql = "UPDATE kingscloud_documents SET doc_json=? WHERE collection_name=? AND doc_key=?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement update = connection.prepareStatement(updateSql)) {
            update.setString(1, json);
            update.setString(2, collection);
            update.setString(3, key);
            int updated = update.executeUpdate();
            if (updated > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO kingscloud_documents (collection_name, doc_key, doc_json) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement insert = connection.prepareStatement(insertSql)) {
            insert.setString(1, collection);
            insert.setString(2, key);
            insert.setString(3, json);
            insert.executeUpdate();
        }
    }

    @Override
    public Optional<Map<String, Object>> find(String collection, String key) throws Exception {
        String sql = "SELECT doc_json FROM kingscloud_documents WHERE collection_name=? AND doc_key=?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, collection);
            statement.setString(2, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                String json = resultSet.getString("doc_json");
                return Optional.of(mapper.readValue(json, MAP_TYPE));
            }
        }
    }

    @Override
    public List<Map<String, Object>> findAll(String collection) throws Exception {
        String sql = "SELECT doc_json FROM kingscloud_documents WHERE collection_name=?";
        List<Map<String, Object>> documents = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, collection);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String json = resultSet.getString("doc_json");
                    documents.add(mapper.readValue(json, MAP_TYPE));
                }
            }
        }
        return documents;
    }

    @Override
    public void delete(String collection, String key) throws Exception {
        String sql = "DELETE FROM kingscloud_documents WHERE collection_name=? AND doc_key=?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, collection);
            statement.setString(2, key);
            statement.executeUpdate();
        }
    }

    @Override
    public void close() {
        if (dataSource instanceof HikariDataSource hikariDataSource) {
            hikariDataSource.close();
        }
    }

    private void ensureTable() throws Exception {
        String sql = """
                CREATE TABLE IF NOT EXISTS kingscloud_documents (
                    collection_name VARCHAR(128) NOT NULL,
                    doc_key VARCHAR(190) NOT NULL,
                    doc_json TEXT NOT NULL,
                    PRIMARY KEY (collection_name, doc_key)
                )
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }
}
