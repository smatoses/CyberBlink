package com.indenova.esigna.cyberblink.domain.message;

public enum AuditEventType {
    MESSAGE_CREATED,
    WARNING_VIEWED,
    ACCESS_CANCELLED,
    DELIVERY_PREPARED,
    ACK_RECEIVED,
    CONTENT_DESTROYED,
    REPLAY_BLOCKED,
    DELIVERY_SESSION_EXPIRED,
    DESTRUCTION_FAILED,
    DESTRUCTION_RETRIED,
    ERROR
}
