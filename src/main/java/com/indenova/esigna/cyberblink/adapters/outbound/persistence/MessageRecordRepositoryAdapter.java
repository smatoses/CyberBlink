package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MessageRecordRepositoryAdapter implements MessageRepository {

    private final MessageRecordJpaRepository jpa;

    @Override
    public MessageRecord save(MessageRecord record) {
        var saved = jpa.save(MessageRecordEntity.fromDomain(record));
        return saved.toDomain();
    }

    @Override
    public Optional<MessageRecord> findByAccessLocator(String locator) {
        return jpa.findByAccessLocator(locator).map(MessageRecordEntity::toDomain);
    }

    @Override
    public Optional<MessageRecord> findByStatusToken(String statusToken) {
        return jpa.findByStatusToken(statusToken).map(MessageRecordEntity::toDomain);
    }
}
