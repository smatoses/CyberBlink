package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.AcknowledgeMessageDeliveryUseCase;
import com.indenova.esigna.cyberblink.application.message.PrepareMessageDeliveryUseCase;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageAccessController.class)
class MessageAccessControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean MessageRepository messageRepository;
    @MockitoBean PrepareMessageDeliveryUseCase prepareMessageDeliveryUseCase;
    @MockitoBean AcknowledgeMessageDeliveryUseCase acknowledgeMessageDeliveryUseCase;

    @Test
    void getWarning_returns200() throws Exception {
        var record = MessageRecord.reconstitute(
                UUID.randomUUID(),
                "locator123",
                "verifier123",
                "status123",
                MessageStatus.PENDING,
                12,
                "contents/2026/03/31/test.bin",
                "checksum123",
                Instant.parse("2026-03-31T10:00:00Z"),
                null,
                null,
                null
        );
        when(messageRepository.findByAccessLocator("locator123")).thenReturn(Optional.of(record));

        mockMvc.perform(get("/api/access/locator123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.canAccept").value(true))
                .andExpect(jsonPath("$.canCancel").value(true));
    }

    @Test
    void postPrepare_returns200() throws Exception {
        var accessKey = Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[] {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16,
                17, 18, 19, 20, 21, 22, 23, 24,
                25, 26, 27, 28, 29, 30, 31, 32
        });
        var result = new PrepareMessageDeliveryUseCase.Result(
                UUID.randomUUID(),
                "ack-token",
                new PrepareMessageDeliveryUseCase.CipherEnvelopeResponse("1", "AES/GCM/NoPadding", "AAAA", "BBBB", null)
        );
        when(prepareMessageDeliveryUseCase.execute(any())).thenReturn(result);

        mockMvc.perform(post("/api/access/locator123/prepare")
                        .contentType("application/json")
                        .content(String.format("{\"accessKey\":\"%s\"}", accessKey)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ackToken").value("ack-token"))
                .andExpect(jsonPath("$.envelope.algorithm").value("AES/GCM/NoPadding"));
    }

    @Test
    void postAck_returns204() throws Exception {
        mockMvc.perform(post("/api/access/locator123/ack")
                        .contentType("application/json")
                        .content("{\"deliveryId\":\"00000000-0000-0000-0000-000000000001\",\"ackToken\":\"ack-token\"}"))
                .andExpect(status().isNoContent());
    }
}