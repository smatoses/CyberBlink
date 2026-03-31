package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface AuditEventJpaRepository extends JpaRepository<AuditEventEntity, String> {
}
