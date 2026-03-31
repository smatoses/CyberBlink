package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.stereotype.Service;

@Service
public class RetryFailedDestructionUseCase {

    private final MessageRepository messageRepository;
    private final ContentStore contentStore;
    private final AuditLogger auditLogger;

    public RetryFailedDestructionUseCase(MessageRepository messageRepository,
                                         ContentStore contentStore,
                                         AuditLogger auditLogger) {
        this.messageRepository = messageRepository;
        this.contentStore = contentStore;
        this.auditLogger = auditLogger;
    }

    public void execute(Command command) {
        MessageRecord record = messageRepository.findByAccessLocator(command.locator())
                .orElseThrow(() -> new IllegalArgumentException("Unknown access locator"));

        if (record.getStatus() != MessageStatus.ERROR) {
            throw new IllegalStateException("Retry is only available for failed destruction");
        }

        contentStore.delete(record.getStoragePath());
        record.markConsumedAfterRetry();
        messageRepository.save(record);
        auditLogger.log(record.getId(), AuditEventType.DESTRUCTION_RETRIED, record.getStoragePath());
        auditLogger.log(record.getId(), AuditEventType.CONTENT_DESTROYED, record.getStoragePath());
    }

    public record Command(String locator) {}
}