package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface MessageRecordJpaRepository extends JpaRepository<MessageRecordEntity, String> {
    Optional<MessageRecordEntity> findByAccessLocator(String accessLocator);
    Optional<MessageRecordEntity> findByStatusToken(String statusToken);
}
