package com.javahire.service;

import com.javahire.config.ResumeStorageProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Stores and retrieves resume files safely:
 * UUID storage keys, normalized path-traversal protection, size limits, and magic-byte validation.
 */
@Service
public class ResumeStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".doc", ".docx");

    // PDF: %PDF | DOC (OLE2): D0 CF 11 E0 | DOCX (ZIP): PK 03 04
    private static final byte[] PDF_MAGIC = new byte[]{0x25, 0x50, 0x44, 0x46};
    private static final byte[] DOC_MAGIC = new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0};
    private static final byte[] ZIP_MAGIC = new byte[]{0x50, 0x4B, 0x03, 0x04};

    private final Path rootDir;
    private final long maxBytes;

    public ResumeStorageService(ResumeStorageProperties properties) {
        this.rootDir = Paths.get(properties.dir()).toAbsolutePath().normalize();
        this.maxBytes = properties.maxBytes();
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize resume storage directory: " + this.rootDir, ex);
        }
    }

    public record StoredResume(String storageKey, String originalFilename) {}

    public StoredResume store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ResourceException.badRequest("Please attach a resume file (PDF, DOC, or DOCX).");
        }
        if (file.getSize() > maxBytes) {
            throw ResourceException.badRequest("Resume exceeds maximum size of " + (maxBytes / (1024 * 1024)) + " MB.");
        }
        String sanitized = sanitizeFilename(file.getOriginalFilename());
        String ext = extractExtension(sanitized);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw ResourceException.badRequest("Only PDF, DOC, and DOCX resume files are accepted.");
        }
        try (InputStream is = file.getInputStream()) {
            byte[] header = is.readNBytes(4);
            if (!matchesMagicBytes(ext, header)) {
                throw ResourceException.badRequest("File content does not match a valid " + ext.substring(1).toUpperCase(Locale.ROOT) + " document.");
            }
        } catch (IOException ex) {
            throw ResourceException.badRequest("Unable to read uploaded resume file.");
        }
        String key = UUID.randomUUID() + ext;
        Path target = resolveSafe(key);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save resume file", ex);
        }
        return new StoredResume(key, sanitized);
    }

    public StoredResume storeBytes(String filename, byte[] bytes) {
        String sanitized = sanitizeFilename(filename);
        String ext = extractExtension(sanitized);
        if (!ALLOWED_EXTENSIONS.contains(ext) || !matchesMagicBytes(ext, bytes)) {
            throw ResourceException.badRequest("Invalid resume file content.");
        }
        String key = UUID.randomUUID() + ext;
        Path target = resolveSafe(key);
        try {
            Files.write(target, bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write resume file", ex);
        }
        return new StoredResume(key, sanitized);
    }

    public void deleteQuietly(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) return;
        try {
            Files.deleteIfExists(resolveSafe(storageKey));
        } catch (IOException | ResourceException ignored) {
            // Safe cleanup: ignore missing/invalid refs without failing profile updates
        }
    }

    public Resource loadAsResource(String storageKey) {
        Path path = resolveSafe(storageKey);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw ResourceException.notFound("Resume file could not be found.");
        }
        try {
            return new UrlResource(path.toUri());
        } catch (MalformedURLException ex) {
            throw ResourceException.notFound("Resume file could not be read.");
        }
    }

    private Path resolveSafe(String storageKey) {
        if (storageKey == null || storageKey.isBlank() || storageKey.contains("..") || storageKey.contains("/") || storageKey.contains("\\")) {
            throw ResourceException.badRequest("Invalid resume reference.");
        }
        Path resolved = rootDir.resolve(storageKey).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw ResourceException.badRequest("Invalid resume path.");
        }
        return resolved;
    }

    static String sanitizeFilename(String raw) {
        if (raw == null || raw.isBlank()) return "resume.pdf";
        String base = raw.replace('\\', '/');
        int idx = base.lastIndexOf('/');
        if (idx >= 0) base = base.substring(idx + 1);
        base = base.replaceAll("[^a-zA-Z0-9._\\- ]", "_").trim();
        if (base.isEmpty()) return "resume.pdf";
        return base.length() > 140 ? base.substring(base.length() - 140) : base;
    }

    private static String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot).toLowerCase(Locale.ROOT) : "";
    }

    private static boolean matchesMagicBytes(String ext, byte[] bytes) {
        if (bytes == null || bytes.length < 4) return false;
        byte[] expected = switch (ext) {
            case ".pdf" -> PDF_MAGIC;
            case ".doc" -> DOC_MAGIC;
            case ".docx" -> ZIP_MAGIC;
            default -> null;
        };
        if (expected == null) return false;
        for (int i = 0; i < 4; i++) {
            if (bytes[i] != expected[i]) return false;
        }
        return true;
    }
}
