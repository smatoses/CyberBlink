package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetMessageStatusUseCaseTest {

    @Mock MessageRepository messageRepository;

    GetMessageStatusUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetMessageStatusUseCase(messageRepository);
    }

    @Test
    void execute_mapsDeliveryPreparedToPending() {
        var record = MessageRecord.reconstitute(
                UUID.randomUUID(),
                "locator123",
                "verifier123",
                "status123",
                MessageStatus.DELIVERY_PREPARED,
                5,
                "contents/2026/03/31/test.bin",
                "checksum",
                Instant.parse("2026-03-31T10:00:00Z"),
                Instant.parse("2026-03-31T10:05:00Z"),
                null,
                null
        );
        when(messageRepository.findByStatusToken("status123")).thenReturn(Optional.of(record));

        var result = useCase.execute(new GetMessageStatusUseCase.Command("status123"));

        assertThat(result.status()).isEqualTo(MessageStatus.PENDING);
        assertThat(result.createdAt()).isEqualTo(record.getCreatedAt());
    }

    @Test
    void execute_returnsConsumedStatus() {
        var record = MessageRecord.reconstitute(
                UUID.randomUUID(),
                "locator123",
                "verifier123",
                "status123",
                MessageStatus.CONSUMED,
                5,
                "contents/2026/03/31/test.bin",
                "checksum",
                Instant.parse("2026-03-31T10:00:00Z"),
                Instant.parse("2026-03-31T10:05:00Z"),
                Instant.parse("2026-03-31T10:10:00Z"),
                null
        );
        when(messageRepository.findByStatusToken("status123")).thenReturn(Optional.of(record));

        var result = useCase.execute(new GetMessageStatusUseCase.Command("status123"));

        assertThat(result.status()).isEqualTo(MessageStatus.CONSUMED);
        assertThat(result.consumedAt()).isEqualTo(record.getConsumedAt());
    }
}