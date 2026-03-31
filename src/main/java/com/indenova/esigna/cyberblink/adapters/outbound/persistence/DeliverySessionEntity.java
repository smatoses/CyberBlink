package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.DeliverySessionState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "delivery_session", indexes = {
    @Index(name = "idx_delivery_session_message_state", columnList = "messageId,state")
})
@Getter
@Setter
@NoArgsConstructor
public class DeliverySessionEntity {

    @Id
    @Column(columnDefinition = "VARCHAR(36)")
    private String id;

    @Column(nullable = false)
    private String messageId;

    @Column(nullable = false)
    private String ackTokenHash;

    @Column(nullable = false)
    private Instant preparedAt;

    @Column(nullable = false)
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliverySessionState state;

    public static DeliverySessionEntity fromDomain(DeliverySession session) {
        var entity = new DeliverySessionEntity();
        entity.id = session.getId().toString();
        entity.messageId = session.getMessageId().toString();
        entity.ackTokenHash = session.getAckTokenHash();
        entity.preparedAt = session.getPreparedAt();
        entity.expiresAt = session.getExpiresAt();
        entity.state = session.getState();
        return entity;
    }

    public DeliverySession toDomain() {
        return DeliverySession.reconstitute(
                UUID.fromString(id), UUID.fromString(messageId),
                ackTokenHash, preparedAt, expiresAt, state);
    }
}
