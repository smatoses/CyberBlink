package com.indenova.esigna.cyberblink.integration.message;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RetryFailedDestructionFlowTest {

    @Autowired MockMvc mockMvc;
    @Autowired MessageRepository messageRepository;

    @MockitoBean ContentStore contentStore;
    @MockitoBean AuditLogger auditLogger;

    @Test
    void retry_retriesFailedDestructionAndMarksConsumed() throws Exception {
        var record = MessageRecord.create(
            "locator-retry",
                "verifier123",
            "status-retry",
                20,
                "contents/2026/03/31/retry.bin",
                "checksum123");
        record.markError("DESTRUCTION_FAILED");
        messageRepository.save(record);
        doNothing().when(contentStore).delete(record.getStoragePath());

        mockMvc.perform(post("/api/access/locator-retry/retry-destruction"))
                .andExpect(status().isNoContent());

        var reloaded = messageRepository.findByAccessLocator("locator-retry").orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(MessageStatus.CONSUMED);
        verify(contentStore).delete(record.getStoragePath());
    }
}