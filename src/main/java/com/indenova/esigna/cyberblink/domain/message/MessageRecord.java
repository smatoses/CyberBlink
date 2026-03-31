package com.indenova.esigna.cyberblink.domain.message;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain aggregate root for an ephemeral one-time message.
 * Plaintext never enters this class; it works only with tokens, paths, and checksums.
 */
public class MessageRecord {

    private final UUID id;
    private final String accessLocator;
    private final String accessKeyVerifier;
    private final String statusToken;
    private MessageStatus status;
    private final int characterCount;
    private final String storagePath;
    private final String checksum;
    private final Instant createdAt;
    private Instant preparedAt;
    private Instant consumedAt;
    private String errorCode;

    private MessageRecord(UUID id, String accessLocator, String accessKeyVerifier,
                          String statusToken, int characterCount,
                          String storagePath, String checksum, Instant createdAt) {
        this.id = id;
        this.accessLocator = accessLocator;
        this.accessKeyVerifier = accessKeyVerifier;
        this.statusToken = statusToken;
        this.status = MessageStatus.PENDING;
        this.characterCount = characterCount;
        this.storagePath = storagePath;
        this.checksum = checksum;
        this.createdAt = createdAt;
    }

    public static MessageRecord create(String accessLocator, String accessKeyVerifier,
                                       String statusToken, int characterCount,
                                       String storagePath, String checksum) {
        if (characterCount < 1 || characterCount > 64_000) {
            throw new IllegalArgumentException("characterCount must be between 1 and 64000");
        }
        return new MessageRecord(UUID.randomUUID(), accessLocator, accessKeyVerifier,
                statusToken, characterCount, storagePath, checksum, Instant.now());
    }

    /** Reconstitute from persistence. */
    public static MessageRecord reconstitute(UUID id, String accessLocator, String accessKeyVerifier,
                                              String statusToken, MessageStatus status,
                                              int characterCount, String storagePath,
                                              String checksum, Instant createdAt,
                                              Instant preparedAt, Instant consumedAt,
                                              String errorCode) {
        MessageRecord r = new MessageRecord(id, accessLocator, accessKeyVerifier,
                statusToken, characterCount, storagePath, checksum, createdAt);
        r.status = status;
        r.preparedAt = preparedAt;
        r.consumedAt = consumedAt;
        r.errorCode = errorCode;
        return r;
    }

    public void markDeliveryPrepared() {
        if (this.status != MessageStatus.PENDING) {
            throw new IllegalStateException("Can only prepare delivery from PENDING state");
        }
        this.status = MessageStatus.DELIVERY_PREPARED;
        this.preparedAt = Instant.now();
    }

    public void markConsumed() {
        if (this.status != MessageStatus.DELIVERY_PREPARED) {
            throw new IllegalStateException("Can only consume from DELIVERY_PREPARED state");
        }
        this.status = MessageStatus.CONSUMED;
        this.consumedAt = Instant.now();
    }

    public void markConsumedAfterRetry() {
        if (this.status != MessageStatus.ERROR) {
            throw new IllegalStateException("Can only consume after retry from ERROR state");
        }
        this.status = MessageStatus.CONSUMED;
        this.consumedAt = Instant.now();
    }

    public void markError(String errorCode) {
        this.status = MessageStatus.ERROR;
        this.errorCode = errorCode;
    }

    public void revertToPending() {
        if (this.status != MessageStatus.DELIVERY_PREPARED) {
            throw new IllegalStateException("Can only revert to PENDING from DELIVERY_PREPARED");
        }
        this.status = MessageStatus.PENDING;
        this.preparedAt = null;
    }

    public boolean isPending() { return status == MessageStatus.PENDING; }
    public boolean isDeliveryPrepared() { return status == MessageStatus.DELIVERY_PREPARED; }
    public boolean isConsumed() { return status == MessageStatus.CONSUMED; }
    public boolean isError() { return status == MessageStatus.ERROR; }
    public boolean isAccessible() { return status == MessageStatus.PENDING || status == MessageStatus.DELIVERY_PREPARED; }

    public UUID getId() { return id; }
    public String getAccessLocator() { return accessLocator; }
    public String getAccessKeyVerifier() { return accessKeyVerifier; }
    public String getStatusToken() { return statusToken; }
    public MessageStatus getStatus() { return status; }
    public int getCharacterCount() { return characterCount; }
    public String getStoragePath() { return storagePath; }
    public String getChecksum() { return checksum; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPreparedAt() { return preparedAt; }
    public Instant getConsumedAt() { return consumedAt; }
    public String getErrorCode() { return errorCode; }
}
