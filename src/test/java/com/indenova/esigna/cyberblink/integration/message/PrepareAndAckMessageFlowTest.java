package com.indenova.esigna.cyberblink.integration.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.indenova.esigna.cyberblink.application.message.PrepareMessageDeliveryUseCase;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PrepareAndAckMessageFlowTest {

    @Autowired MockMvc mockMvc;
    @Autowired MessageRepository messageRepository;
        private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean ContentStore contentStore;
    @MockitoBean AuditLogger auditLogger;

    @Test
    void prepare_thenAck_consumesMessageAndBlocksReplay() throws Exception {
        var key = new byte[] {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16,
                17, 18, 19, 20, 21, 22, 23, 24,
                25, 26, 27, 28, 29, 30, 31, 32
        };
        var accessKey = Base64.getUrlEncoder().withoutPadding().encodeToString(key);
        var record = MessageRecord.create(
                "locator123",
                PrepareMessageDeliveryUseCase.hashAccessKey(key),
                "status123",
                20,
                "contents/2026/03/31/test.bin",
                "checksum123");
        messageRepository.save(record);
        when(contentStore.load(record.getStoragePath())).thenReturn(new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 21, 22, 23});
        doNothing().when(auditLogger).log(any(), any(), any());

        var prepareResult = mockMvc.perform(post("/api/access/locator123/prepare")
                        .contentType("application/json")
                        .content(String.format("{\"accessKey\":\"%s\"}", accessKey)))
                .andExpect(status().isOk())
                .andReturn();

        var payload = objectMapper.readTree(prepareResult.getResponse().getContentAsString());
        var deliveryId = payload.get("deliveryId").asText();
        var ackToken = payload.get("ackToken").asText();

        mockMvc.perform(post("/api/access/locator123/ack")
                        .contentType("application/json")
                        .content(String.format("{\"deliveryId\":\"%s\",\"ackToken\":\"%s\"}", deliveryId, ackToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/access/locator123"))
                .andExpect(status().isNotFound());

        verify(contentStore).delete(record.getStoragePath());
        assertThat(messageRepository.findByAccessLocator("locator123")).isPresent();
        assertThat(messageRepository.findByAccessLocator("locator123").orElseThrow().getStatus()).isEqualTo(MessageStatus.CONSUMED);
    }
}