package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.DeliverySessionRepository;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

@Service
public class AcknowledgeMessageDeliveryUseCase {

    private final MessageRepository messageRepository;
    private final ContentStore contentStore;
    private final DeliverySessionRepository deliverySessionRepository;
    private final AuditLogger auditLogger;

    public AcknowledgeMessageDeliveryUseCase(MessageRepository messageRepository,
                                             ContentStore contentStore,
                                             DeliverySessionRepository deliverySessionRepository,
                                             AuditLogger auditLogger) {
        this.messageRepository = messageRepository;
        this.contentStore = contentStore;
        this.deliverySessionRepository = deliverySessionRepository;
        this.auditLogger = auditLogger;
    }

    public void execute(Command command) {
        DeliverySession session = deliverySessionRepository.findById(command.deliveryId())
                .orElseThrow(() -> new IllegalArgumentException("Delivery session not found"));

        if (!session.getAckTokenHash().equals(hashAckToken(command.ackToken()))) {
            throw new IllegalArgumentException("Invalid ack token");
        }

        MessageRecord record = messageRepository.findByAccessLocator(command.locator())
                .orElseThrow(() -> new IllegalArgumentException("Unknown access locator"));

        try {
            contentStore.delete(record.getStoragePath());
            session.ack();
            record.markConsumed();
            deliverySessionRepository.save(session);
            messageRepository.save(record);
            auditLogger.log(record.getId(), AuditEventType.ACK_RECEIVED, "deliveryId=" + session.getId());
            auditLogger.log(record.getId(), AuditEventType.CONTENT_DESTROYED, record.getStoragePath());
        } catch (RuntimeException ex) {
            record.markError("DESTRUCTION_FAILED");
            messageRepository.save(record);
            auditLogger.log(record.getId(), AuditEventType.DESTRUCTION_FAILED, ex.getMessage());
            throw ex;
        }
    }

    public static String hashAckToken(String ackToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(ackToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Cannot hash ack token", e);
        }
    }

    public record Command(String locator, UUID deliveryId, String ackToken) {}
}