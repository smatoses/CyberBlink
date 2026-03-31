package com.indenova.esigna.cyberblink.adapters.outbound.storage;

import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * T013 – Date-sharded filesystem storage adapter.
 *
 * <p>Stored file format: [iv (12 bytes)] [ciphertext (N bytes)]</p>
 *
 * <p>Path format: {configured-base-path}/YYYY/MM/DD/{messageId}.bin</p>
 */
@Component
public class FileSystemCipherContentStore implements ContentStore {

    static final int IV_LENGTH = 12;

    private final String basePath;

    public FileSystemCipherContentStore(@Value("${cyberblink.storage.base-path:./contents}") String basePath) {
        this.basePath = basePath;
    }

    @Override
    public String store(UUID messageId, Instant date, byte[] iv, byte[] ciphertext) {
        var relativePath = buildRelativePath(messageId, date);
        var absolute = Path.of(basePath).resolve(relativePath);
        try {
            Files.createDirectories(absolute.getParent());
            // File layout: 12-byte IV + ciphertext
            var buffer = ByteBuffer.allocate(IV_LENGTH + ciphertext.length);
            buffer.put(iv, 0, IV_LENGTH);
            buffer.put(ciphertext);
            Files.write(absolute, buffer.array());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store cipher content at " + relativePath, e);
        }
        return storageRootPath() + "/" + relativePath;
    }

    @Override
    public byte[] load(String storagePath) {
        var absolute = resolveAbsolute(storagePath);
        try {
            return Files.readAllBytes(absolute);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load cipher content from " + storagePath, e);
        }
    }

    @Override
    public void delete(String storagePath) {
        var absolute = resolveAbsolute(storagePath);
        try {
            Files.deleteIfExists(absolute);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete cipher content at " + storagePath, e);
        }
    }

    @Override
    public boolean exists(String storagePath) {
        return Files.exists(resolveAbsolute(storagePath));
    }

    // ---- private helpers ----

    private String buildRelativePath(UUID messageId, Instant date) {
        var zdt = ZonedDateTime.ofInstant(date, ZoneOffset.UTC);
        return String.format("%04d/%02d/%02d/%s.bin",
                zdt.getYear(), zdt.getMonthValue(), zdt.getDayOfMonth(), messageId);
    }

    private Path resolveAbsolute(String storagePath) {
        var storageRoot = storageRootPath();
        // storagePath = "<configured-base-path>/YYYY/MM/DD/{id}.bin"
        // Strip the configured root prefix and resolve the date-shard portion against basePath.
        if (storagePath.startsWith(storageRoot + "/")) {
            return Path.of(basePath).resolve(storagePath.substring(storageRoot.length() + 1));
        }
        if (storagePath.startsWith("target/contents/")) {
            return Path.of(basePath).resolve(storagePath.substring("target/contents/".length()));
        }
        if (storagePath.startsWith("contents/")) {
            return Path.of(basePath).resolve(storagePath.substring("contents/".length()));
        }
        return Path.of(basePath).resolve(storagePath);
    }

    private String storageRootPath() {
        return Path.of(basePath).normalize().toString().replace('\\', '/');
    }
}
