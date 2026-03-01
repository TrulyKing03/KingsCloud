package dev.trulyking.kingscloud.api.template;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;

public interface TemplateManager {
    Collection<Template> templates();

    Collection<Template> templates(String name);

    Optional<Template> template(String name, String version);

    Template create(String name, String version, Path sourceDirectory, boolean overwrite) throws Exception;

    Path cloneToWorkingDirectory(String name, String version, Path destinationDirectory, boolean overwrite) throws Exception;
}

