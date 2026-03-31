package com.indenova.esigna.cyberblink.domain.message;

import java.time.Instant;
import java.util.UUID;

/**
 * Transient reservation coordinating prepare + ack without double-consumption.
 */
public class DeliverySession {

    private final UUID id;
    private final UUID messageId;
    private final String ackTokenHash;
    private final Instant preparedAt;
    private final Instant expiresAt;
    private DeliverySessionState state;

    private DeliverySession(UUID id, UUID messageId, String ackTokenHash,
                             Instant preparedAt, Instant expiresAt, DeliverySessionState state) {
        this.id = id;
        this.messageId = messageId;
        this.ackTokenHash = ackTokenHash;
        this.preparedAt = preparedAt;
        this.expiresAt = expiresAt;
        this.state = state;
    }

    public static DeliverySession open(UUID messageId, String ackTokenHash, Instant expiresAt) {
        return new DeliverySession(UUID.randomUUID(), messageId, ackTokenHash,
                Instant.now(), expiresAt, DeliverySessionState.OPEN);
    }

    public static DeliverySession reconstitute(UUID id, UUID messageId, String ackTokenHash,
                                                Instant preparedAt, Instant expiresAt,
                                                DeliverySessionState state) {
        return new DeliverySession(id, messageId, ackTokenHash, preparedAt, expiresAt, state);
    }

    public void ack() {
        if (state != DeliverySessionState.OPEN) {
            throw new IllegalStateException("Session is not OPEN");
        }
        this.state = DeliverySessionState.ACKED;
    }

    public void expire() {
        if (state == DeliverySessionState.OPEN) {
            this.state = DeliverySessionState.EXPIRED;
        }
    }

    public boolean isOpen() { return state == DeliverySessionState.OPEN; }
    public boolean isExpired() { return expiresAt.isBefore(Instant.now()) || state == DeliverySessionState.EXPIRED; }

    public UUID getId() { return id; }
    public UUID getMessageId() { return messageId; }
    public String getAckTokenHash() { return ackTokenHash; }
    public Instant getPreparedAt() { return preparedAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public DeliverySessionState getState() { return state; }
}
