package tn.esprit.tools;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

public final class UploadStorage {

    private UploadStorage() {
    }

    public static Path root() {
        Path configured = Path.of(AppConfig.get("uploads.root", "../skillora-shared/uploads"));
        if (!configured.isAbsolute()) {
            Path fromWorkingDirectory = Path.of("").toAbsolutePath().resolve(configured).normalize();
            if (Files.exists(fromWorkingDirectory)) {
                return fromWorkingDirectory;
            }

            Path siblingWorkspaceUploads = findSiblingWorkspaceUploads();
            if (siblingWorkspaceUploads != null) {
                return siblingWorkspaceUploads;
            }

            configured = fromWorkingDirectory;
        }
        return configured.normalize();
    }

    public static String publicPrefix() {
        String prefix = AppConfig.get("uploads.publicPrefix", "/uploads").replace("\\", "/").trim();
        if (prefix.isEmpty()) {
            return "/uploads";
        }
        return prefix.startsWith("/") ? stripTrailingSlash(prefix) : "/" + stripTrailingSlash(prefix);
    }

    public static String store(File source, String publicSubDirectory) throws IOException {
        String extension = extensionOf(source.getName());
        return store(source.toPath(), publicSubDirectory, UUID.randomUUID() + extension);
    }

    public static String store(Path source, String publicSubDirectory, String fileName) throws IOException {
        String normalizedSubDirectory = normalizeRelativeDirectory(publicSubDirectory);
        Path targetDir = root().resolve(normalizedSubDirectory).normalize();
        Files.createDirectories(targetDir);
        Path destination = targetDir.resolve(sanitizeFileName(fileName)).normalize();
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return toPublicPath(normalizedSubDirectory, destination.getFileName().toString());
    }

    public static String writeBytes(byte[] bytes, String publicSubDirectory, String preferredFileName) throws IOException {
        String normalizedSubDirectory = normalizeRelativeDirectory(publicSubDirectory);
        Path targetDir = root().resolve(normalizedSubDirectory).normalize();
        Files.createDirectories(targetDir);
        Path destination = targetDir.resolve(sanitizeFileName(preferredFileName)).normalize();
        Files.write(destination, bytes);
        return toPublicPath(normalizedSubDirectory, destination.getFileName().toString());
    }

    public static Path resolve(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new IllegalStateException("No file path is available.");
        }

        String value = storedPath.trim().replace("\\", "/");
        Path path = resolvePublicOrLegacyPath(value);
        if (path == null) {
            if (value.startsWith("file:")) {
                path = Path.of(URI.create(value));
            } else {
                path = Path.of(value);
                if (!path.isAbsolute()) {
                    path = Path.of("").toAbsolutePath().resolve(path);
                }
            }
        }

        Path normalized = path.normalize();
        if (!Files.exists(normalized)) {
            Path migrated = resolveMigratedLegacyLesson(value);
            if (migrated != null && Files.exists(migrated)) {
                return migrated.normalize();
            }
            throw new IllegalStateException("Uploaded file not found: " + normalized.toAbsolutePath());
        }
        return normalized;
    }

    public static String toFileUrl(String storedPath) {
        return resolve(storedPath).toUri().toString();
    }

    private static Path resolvePublicOrLegacyPath(String value) {
        String prefix = publicPrefix();
        if (value.equals(prefix)) {
            return root();
        }
        if (value.startsWith(prefix + "/")) {
            return root().resolve(value.substring(prefix.length() + 1));
        }
        if (value.startsWith("uploads/")) {
            return root().resolve(value.substring("uploads/".length()));
        }
        return null;
    }

    private static Path resolveMigratedLegacyLesson(String value) {
        if (!value.startsWith("uploads/lessons/")) {
            return null;
        }
        String fileName = Path.of(value).getFileName().toString();
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) {
            return root().resolve("lessons/pdf").resolve(fileName);
        }
        if (lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".m4v")
                || lower.endsWith(".mkv") || lower.endsWith(".webm")) {
            return root().resolve("lessons/video").resolve(fileName);
        }
        return null;
    }

    private static String toPublicPath(String subDirectory, String fileName) {
        return publicPrefix() + "/" + normalizeRelativeDirectory(subDirectory) + "/" + fileName;
    }

    private static String normalizeRelativeDirectory(String directory) {
        String normalized = directory == null ? "" : directory.trim().replace("\\", "/");
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.contains("..")) {
            throw new IllegalArgumentException("Upload directory cannot contain '..'.");
        }
        return normalized;
    }

    private static String sanitizeFileName(String fileName) {
        String sanitized = fileName == null ? "" : fileName.replaceAll("[^a-zA-Z0-9._-]", "-");
        return sanitized.isBlank() ? UUID.randomUUID().toString() : sanitized;
    }

    private static String extensionOf(String name) {
        int dotIndex = name.lastIndexOf('.');
        return dotIndex >= 0 ? name.substring(dotIndex) : "";
    }

    private static String stripTrailingSlash(String value) {
        while (value.endsWith("/") && value.length() > 1) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private static Path findSiblingWorkspaceUploads() {
        Path cursor = Path.of("").toAbsolutePath().normalize();
        while (cursor != null) {
            Path candidate = cursor.resolve("skillora-shared/uploads").normalize();
            if (Files.exists(candidate)) {
                return candidate;
            }
            cursor = cursor.getParent();
        }
        return null;
    }
}
