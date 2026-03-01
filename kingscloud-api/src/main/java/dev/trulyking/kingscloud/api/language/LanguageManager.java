package dev.trulyking.kingscloud.api.language;

import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public interface LanguageManager {
    void loadAll(Path languageDirectory) throws Exception;

    Set<String> locales();

    String render(String locale, String key, Map<String, String> placeholders);
}

