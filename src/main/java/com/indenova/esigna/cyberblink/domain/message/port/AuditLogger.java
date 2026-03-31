package com.indenova.esigna.cyberblink.domain.message.port;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;

import java.util.UUID;

/**
 * Output port: operational audit logging.
 */
public interface AuditLogger {
    void log(UUID messageId, AuditEventType type, String details);
}
