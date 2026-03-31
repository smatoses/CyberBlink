package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.DeliverySessionState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface DeliverySessionJpaRepository extends JpaRepository<DeliverySessionEntity, String> {
    Optional<DeliverySessionEntity> findByMessageIdAndState(String messageId, DeliverySessionState state);
}
