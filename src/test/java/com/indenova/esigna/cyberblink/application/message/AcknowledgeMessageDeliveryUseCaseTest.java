package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.DeliverySessionState;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.DeliverySessionRepository;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcknowledgeMessageDeliveryUseCaseTest {

    @Mock MessageRepository messageRepository;
    @Mock ContentStore contentStore;
    @Mock DeliverySessionRepository deliverySessionRepository;
    @Mock AuditLogger auditLogger;

    AcknowledgeMessageDeliveryUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AcknowledgeMessageDeliveryUseCase(messageRepository, contentStore, deliverySessionRepository, auditLogger);
    }

    @Test
    void execute_deletesContentAndMarksConsumed() {
        var messageId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var record = MessageRecord.reconstitute(
                messageId,
                "locator123",
                "verifier123",
                "status123",
                MessageStatus.DELIVERY_PREPARED,
                12,
                "contents/2026/03/31/test.bin",
                "checksum123",
                Instant.parse("2026-03-31T10:00:00Z"),
                Instant.parse("2026-03-31T10:05:00Z"),
                null,
                null
        );
        var session = DeliverySession.reconstitute(
                sessionId,
                messageId,
                AcknowledgeMessageDeliveryUseCase.hashAckToken("ack-token"),
                Instant.parse("2026-03-31T10:05:00Z"),
                Instant.now().plusSeconds(600),
                DeliverySessionState.OPEN
        );

        when(deliverySessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(messageRepository.findByAccessLocator("locator123")).thenReturn(Optional.of(record));
        doNothing().when(contentStore).delete(record.getStoragePath());
        when(deliverySessionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(messageRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(new AcknowledgeMessageDeliveryUseCase.Command("locator123", sessionId, "ack-token"));

        verify(contentStore).delete(record.getStoragePath());
        verify(messageRepository).save(any(MessageRecord.class));
        verify(deliverySessionRepository).save(any(DeliverySession.class));
        verify(auditLogger, atLeastOnce()).log(eq(messageId), any(), any());
    }

    @Test
    void execute_withWrongAckToken_fails() {
        var sessionId = UUID.randomUUID();
        var session = DeliverySession.reconstitute(
                sessionId,
                UUID.randomUUID(),
                AcknowledgeMessageDeliveryUseCase.hashAckToken("expected"),
                Instant.now(),
                Instant.now().plusSeconds(600),
                DeliverySessionState.OPEN
        );
        when(deliverySessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                useCase.execute(new AcknowledgeMessageDeliveryUseCase.Command("locator123", sessionId, "wrong")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}