package com.indenova.esigna.cyberblink.domain.message.port;

import com.indenova.esigna.cyberblink.domain.message.DeliverySession;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port: persistence of DeliverySession.
 */
public interface DeliverySessionRepository {
    DeliverySession save(DeliverySession session);
    Optional<DeliverySession> findOpenByMessageId(UUID messageId);
    Optional<DeliverySession> findById(UUID sessionId);
}
