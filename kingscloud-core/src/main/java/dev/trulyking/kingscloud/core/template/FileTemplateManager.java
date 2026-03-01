package dev.trulyking.kingscloud.core.template;

import dev.trulyking.kingscloud.api.template.Template;
import dev.trulyking.kingscloud.api.template.TemplateManager;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class FileTemplateManager implements TemplateManager {
    private final Path templateRoot;

    public FileTemplateManager(Path templateRoot) throws IOException {
        this.templateRoot = templateRoot;
        Files.createDirectories(templateRoot);
    }

    @Override
    public Collection<Template> templates() {
        try {
            if (Files.notExists(templateRoot)) {
                return List.of();
            }
            List<Template> templates = new ArrayList<>();
            try (var nameDirs = Files.list(templateRoot)) {
                for (Path nameDir : nameDirs.collect(Collectors.toList())) {
                    if (!Files.isDirectory(nameDir)) {
                        continue;
                    }
                    String name = nameDir.getFileName().toString();
                    try (var versionDirs = Files.list(nameDir)) {
                        for (Path versionDir : versionDirs.collect(Collectors.toList())) {
                            if (!Files.isDirectory(versionDir)) {
                                continue;
                            }
                            templates.add(new Template(
                                    name,
                                    versionDir.getFileName().toString(),
                                    versionDir,
                                    Instant.ofEpochMilli(Files.getLastModifiedTime(versionDir).toMillis())
                            ));
                        }
                    }
                }
            }
            templates.sort(Comparator.comparing(Template::name).thenComparing(Template::version));
            return templates;
        } catch (IOException exception) {
            return List.of();
        }
    }

    @Override
    public Collection<Template> templates(String name) {
        return templates().stream()
                .filter(template -> template.name().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Template> template(String name, String version) {
        Path path = templateRoot.resolve(name).resolve(version);
        if (Files.notExists(path) || !Files.isDirectory(path)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Template(
                    name,
                    version,
                    path,
                    Instant.ofEpochMilli(Files.getLastModifiedTime(path).toMillis())
            ));
        } catch (IOException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Template create(String name, String version, Path sourceDirectory, boolean overwrite) throws Exception {
        if (Files.notExists(sourceDirectory) || !Files.isDirectory(sourceDirectory)) {
            throw new IllegalArgumentException("Source directory does not exist: " + sourceDirectory);
        }

        Path destination = templateRoot.resolve(name).resolve(version);
        if (Files.exists(destination)) {
            if (!overwrite) {
                throw new IllegalStateException("Template version already exists: " + name + "/" + version);
            }
            deleteRecursively(destination);
        }

        Files.createDirectories(destination.getParent());
        copyDirectory(sourceDirectory, destination);
        return new Template(name, version, destination, Instant.now());
    }

    @Override
    public Path cloneToWorkingDirectory(String name, String version, Path destinationDirectory, boolean overwrite) throws Exception {
        Template template = template(name, version)
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + name + "/" + version));
        if (Files.exists(destinationDirectory)) {
            if (!overwrite) {
                throw new IllegalStateException("Destination already exists: " + destinationDirectory);
            }
            deleteRecursively(destinationDirectory);
        }
        copyDirectory(template.path(), destinationDirectory);
        return destinationDirectory;
    }

    private static void copyDirectory(Path source, Path target) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Files.createDirectories(target.resolve(source.relativize(dir)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.copy(file, target.resolve(source.relativize(file)), StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walkFileTree(path, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}

