package com.indenova.esigna.cyberblink.domain.message.port;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;

import java.util.Optional;

/**
 * Output port: persistence of MessageRecord.
 */
public interface MessageRepository {
    MessageRecord save(MessageRecord record);
    Optional<MessageRecord> findByAccessLocator(String locator);
    Optional<MessageRecord> findByStatusToken(String statusToken);
}
