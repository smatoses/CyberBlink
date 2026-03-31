package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.DeliverySessionState;
import com.indenova.esigna.cyberblink.domain.message.port.DeliverySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DeliverySessionRepositoryAdapter implements DeliverySessionRepository {

    private final DeliverySessionJpaRepository jpa;

    @Override
    public DeliverySession save(DeliverySession session) {
        return jpa.save(DeliverySessionEntity.fromDomain(session)).toDomain();
    }

    @Override
    public Optional<DeliverySession> findOpenByMessageId(UUID messageId) {
        return jpa.findByMessageIdAndState(messageId.toString(), DeliverySessionState.OPEN)
                .map(DeliverySessionEntity::toDomain);
    }

    @Override
    public Optional<DeliverySession> findById(UUID sessionId) {
        return jpa.findById(sessionId.toString()).map(DeliverySessionEntity::toDomain);
    }
}
