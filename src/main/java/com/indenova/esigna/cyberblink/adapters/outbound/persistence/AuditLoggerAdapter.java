package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuditLoggerAdapter implements AuditLogger {

    private final AuditEventJpaRepository jpa;

    @Override
    public void log(UUID messageId, AuditEventType type, String details) {
        jpa.save(AuditEventEntity.of(messageId, type, details));
    }
}
