package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_event")
@Getter
@NoArgsConstructor
public class AuditEventEntity {

    @Id
    @Column(columnDefinition = "VARCHAR(36)")
    private String id;

    private String messageId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditEventType eventType;

    @Column(nullable = false)
    private Instant occurredAt;

    @Column(length = 1000)
    private String details;

    public static AuditEventEntity of(UUID messageId, AuditEventType type, String details) {
        var e = new AuditEventEntity();
        e.id = UUID.randomUUID().toString();
        e.messageId = messageId != null ? messageId.toString() : null;
        e.eventType = type;
        e.occurredAt = Instant.now();
        e.details = details;
        return e;
    }
}
