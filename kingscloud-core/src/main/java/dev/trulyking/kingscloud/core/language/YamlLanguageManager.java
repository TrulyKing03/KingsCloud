package dev.trulyking.kingscloud.core.language;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import dev.trulyking.kingscloud.api.language.LanguageManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class YamlLanguageManager implements LanguageManager {
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final String defaultLocale;
    private final Map<String, Map<String, String>> bundles = new ConcurrentHashMap<>();

    public YamlLanguageManager(String defaultLocale) {
        this.defaultLocale = defaultLocale;
    }

    @Override
    public void loadAll(Path languageDirectory) throws Exception {
        Files.createDirectories(languageDirectory);
        List<Path> files;
        try (var stream = Files.list(languageDirectory)) {
            files = stream
                    .filter(path -> !Files.isDirectory(path))
                    .filter(path -> path.getFileName().toString().endsWith(".yml"))
                    .collect(Collectors.toList());
        }

        for (Path file : files) {
            String locale = file.getFileName().toString().replace(".yml", "");
            Map<String, Object> raw = YAML.readValue(file.toFile(), MAP_TYPE);
            Map<String, String> flat = new HashMap<>();
            flatten(raw, "", flat);
            bundles.put(locale, flat);
        }
    }

    @Override
    public Set<String> locales() {
        return bundles.keySet();
    }

    @Override
    public String render(String locale, String key, Map<String, String> placeholders) {
        String content = find(locale, key);
        if (content == null) {
            content = find(defaultLocale, key);
        }
        if (content == null) {
            return key;
        }

        if (placeholders == null || placeholders.isEmpty()) {
            return content;
        }

        String rendered = content;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            rendered = rendered.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return rendered;
    }

    private String find(String locale, String key) {
        Map<String, String> bundle = bundles.get(locale);
        if (bundle == null) {
            return null;
        }
        return bundle.get(key);
    }

    @SuppressWarnings("unchecked")
    private static void flatten(Map<String, Object> source, String parent, Map<String, String> out) {
        if (source == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String key = parent.isEmpty() ? entry.getKey() : parent + "." + entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> map) {
                flatten((Map<String, Object>) map, key, out);
                continue;
            }
            if (value instanceof Collection<?> collection) {
                out.put(key, collection.stream().map(String::valueOf).collect(Collectors.joining(", ")));
                continue;
            }
            out.put(key, String.valueOf(value));
        }
    }
}

