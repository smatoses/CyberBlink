package com.indenova.esigna.cyberblink.integration.message;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccessLinkNonExpiryTest {

    @Autowired MockMvc mockMvc;
    @Autowired MessageRepository messageRepository;

    @Test
    void accessLink_staysValidUntilConsumed() throws Exception {
        var record = MessageRecord.create(
                "locator-non-expiry",
                "verifier",
                "status-token",
                12,
                "contents/2026/03/31/non-expiry.bin",
                "checksum");
        messageRepository.save(record);

        Thread.sleep(50);

        mockMvc.perform(get("/api/access/locator-non-expiry"))
                .andExpect(status().isOk());
    }

    @Test
    void browserAccessRoute_forwardsToSpaEntryPoint() throws Exception {
        mockMvc.perform(get("/access/locator-non-expiry"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void browserStatusRoute_forwardsToSpaEntryPoint() throws Exception {
        mockMvc.perform(get("/status/status-token"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }
}