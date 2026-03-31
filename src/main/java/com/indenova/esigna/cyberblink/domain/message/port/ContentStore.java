package com.indenova.esigna.cyberblink.domain.message.port;

import java.time.Instant;
import java.util.UUID;

/**
 * Output port: encrypted content file storage (date-sharded filesystem).
 */
public interface ContentStore {
    /**
     * Store an encrypted file and return the relative storage path.
     * @param messageId message UUID (used as filename)
     * @param date      creation date for path sharding
     * @param iv        initialisation vector (12 bytes for AES-256-GCM)
     * @param ciphertext ciphertext with appended authentication tag
    * @return relative path such as {@code <configured-base-path>/2026/03/31/<messageId>.bin}
     */
    String store(UUID messageId, Instant date, byte[] iv, byte[] ciphertext);

    /**
     * Load raw envelope bytes (iv + ciphertext).
     */
    byte[] load(String storagePath);

    /**
     * Delete the encrypted file permanently.
     */
    void delete(String storagePath);

    /**
     * @return true if the file at path exists
     */
    boolean exists(String storagePath);
}
