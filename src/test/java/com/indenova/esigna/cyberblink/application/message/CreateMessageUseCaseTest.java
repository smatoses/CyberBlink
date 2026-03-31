package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.adapters.inbound.http.CipherEnvelope;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * T019 – Unit tests for CreateMessageUseCase.
 * RED phase: verifies use case contract before implementation.
 */
@ExtendWith(MockitoExtension.class)
class CreateMessageUseCaseTest {

    @Mock MessageRepository messageRepository;
    @Mock ContentStore contentStore;
    @Mock AuditLogger auditLogger;

    CreateMessageUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateMessageUseCase(messageRepository, contentStore, auditLogger);
    }

    @Test
    void execute_storesContentAndSavesRecord() {
        var key = new byte[32];
        new SecureRandom().nextBytes(key);
        var iv = new byte[12];
        var ciphertext = new byte[64];
        var envelope = new CipherEnvelope(key, iv, ciphertext, "checksum1", "AES/GCM/NoPadding", 42);

        when(contentStore.store(any(), any(), any(), any())).thenReturn("contents/2025/01/01/abc.bin");
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(auditLogger).log(any(), any(), any());

        var result = useCase.execute(new CreateMessageUseCase.Command(envelope));

        verify(contentStore).store(any(), any(), eq(iv), eq(ciphertext));
        verify(messageRepository).save(any(MessageRecord.class));
        verify(auditLogger).log(any(), any(), any());

        assertThat(result.accessUrl()).contains("/access/");
        assertThat(result.accessUrl()).contains("#k=");
        assertThat(result.statusUrl()).contains("/status/");
    }

    @Test
    void execute_accessUrlContainsBase64UrlEncodedKey() {
        var key = new byte[32];
        new SecureRandom().nextBytes(key);
        var iv = new byte[12];
        var ciphertext = new byte[64];
        var envelope = new CipherEnvelope(key, iv, ciphertext, "checksum2", "AES/GCM/NoPadding", 10);

        when(contentStore.store(any(), any(), any(), any())).thenReturn("contents/2025/01/01/xyz.bin");
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(auditLogger).log(any(), any(), any());

        var result = useCase.execute(new CreateMessageUseCase.Command(envelope));

        // Access URL fragment contains base64url-encoded key (no + or / characters)
        String fragment = result.accessUrl().substring(result.accessUrl().indexOf('#') + 1);
        assertThat(fragment).startsWith("k=");
        String encodedKey = fragment.substring(2);
        assertThat(encodedKey).doesNotContain("+", "/", "=");
    }

    @Test
    void execute_savedRecordHasKeyVerifierNotRawKey() {
        var key = new byte[32];
        new SecureRandom().nextBytes(key);
        var iv = new byte[12];
        var ciphertext = new byte[64];
        var envelope = new CipherEnvelope(key, iv, ciphertext, "checksum3", "AES/GCM/NoPadding", 20);

        when(contentStore.store(any(), any(), any(), any())).thenReturn("contents/2025/01/01/uvw.bin");
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(auditLogger).log(any(), any(), any());

        ArgumentCaptor<MessageRecord> recordCaptor = ArgumentCaptor.forClass(MessageRecord.class);
        useCase.execute(new CreateMessageUseCase.Command(envelope));

        verify(messageRepository).save(recordCaptor.capture());
        MessageRecord saved = recordCaptor.getValue();

        // Verifier is stored, raw key is NOT the verifier
        assertThat(saved.getAccessKeyVerifier()).isNotNull().isNotEmpty();
        // The raw key bytes encoded must differ from the verifier
        var rawKeyB64 = java.util.Base64.getEncoder().encodeToString(key);
        assertThat(saved.getAccessKeyVerifier()).isNotEqualTo(rawKeyB64);
    }
}
