package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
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
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrepareMessageDeliveryUseCaseTest {

    @Mock MessageRepository messageRepository;
    @Mock ContentStore contentStore;
    @Mock DeliverySessionRepository deliverySessionRepository;
    @Mock AuditLogger auditLogger;

    PrepareMessageDeliveryUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PrepareMessageDeliveryUseCase(messageRepository, contentStore, deliverySessionRepository, auditLogger);
    }

    @Test
    void execute_returnsEnvelopeAndAckToken() {
        var messageId = UUID.randomUUID();
        var rawKey = rawKeyBytes();
        var accessKey = encodeAccessKey(rawKey);
        var record = MessageRecord.reconstitute(
                messageId,
                "locator123",
                PrepareMessageDeliveryUseCase.hashAccessKey(rawKey),
                "status123",
                com.indenova.esigna.cyberblink.domain.message.MessageStatus.PENDING,
                12,
                "contents/2026/03/31/test.bin",
                "checksum123",
                Instant.parse("2026-03-31T10:00:00Z"),
                null,
                null,
                null
        );
        when(messageRepository.findByAccessLocator("locator123")).thenReturn(Optional.of(record));
        when(deliverySessionRepository.findOpenByMessageId(messageId)).thenReturn(Optional.empty());
        when(contentStore.load(record.getStoragePath())).thenReturn(new byte[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 20, 21, 22});
        when(deliverySessionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(messageRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(new PrepareMessageDeliveryUseCase.Command("locator123", accessKey));

        assertThat(result.deliveryId()).isNotNull();
        assertThat(result.ackToken()).isNotBlank();
        assertThat(result.envelope().algorithm()).isEqualTo("AES/GCM/NoPadding");
        assertThat(result.envelope().ivBase64()).isNotBlank();
        assertThat(result.envelope().ciphertextBase64()).isNotBlank();
        verify(auditLogger).log(eq(messageId), any(), any());
        verify(messageRepository).save(any(MessageRecord.class));
    }

    @Test
    void execute_withWrongAccessKey_fails() {
        var messageId = UUID.randomUUID();
        var expectedKey = rawKeyBytes();
        var record = MessageRecord.reconstitute(
                messageId,
                "locator123",
                PrepareMessageDeliveryUseCase.hashAccessKey(expectedKey),
                "status123",
                com.indenova.esigna.cyberblink.domain.message.MessageStatus.PENDING,
                12,
                "contents/2026/03/31/test.bin",
                "checksum123",
                Instant.parse("2026-03-31T10:00:00Z"),
                null,
                null,
                null
        );
        when(messageRepository.findByAccessLocator("locator123")).thenReturn(Optional.of(record));

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                useCase.execute(new PrepareMessageDeliveryUseCase.Command("locator123", encodeAccessKey(new byte[] {9, 9, 9, 9}))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void execute_withOpenSession_failsWithConflict() {
        var messageId = UUID.randomUUID();
        var rawKey = rawKeyBytes();
        var record = MessageRecord.reconstitute(
                messageId,
                "locator123",
                PrepareMessageDeliveryUseCase.hashAccessKey(rawKey),
                "status123",
                com.indenova.esigna.cyberblink.domain.message.MessageStatus.PENDING,
                12,
                "contents/2026/03/31/test.bin",
                "checksum123",
                Instant.parse("2026-03-31T10:00:00Z"),
                null,
                null,
                null
        );
        when(messageRepository.findByAccessLocator("locator123")).thenReturn(Optional.of(record));
        when(deliverySessionRepository.findOpenByMessageId(messageId)).thenReturn(Optional.of(
                DeliverySession.open(messageId, "ack-token-hash", Instant.now().plusSeconds(600))));

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                                useCase.execute(new PrepareMessageDeliveryUseCase.Command("locator123", encodeAccessKey(rawKey))))
                .isInstanceOf(IllegalStateException.class);
    }

        private static byte[] rawKeyBytes() {
                return new byte[] {
                                1, 2, 3, 4, 5, 6, 7, 8,
                                9, 10, 11, 12, 13, 14, 15, 16,
                                17, 18, 19, 20, 21, 22, 23, 24,
                                25, 26, 27, 28, 29, 30, 31, 32
                };
        }

        private static String encodeAccessKey(byte[] rawKey) {
                return Base64.getUrlEncoder().withoutPadding().encodeToString(rawKey);
        }
}