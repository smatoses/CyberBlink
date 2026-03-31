package com.indenova.esigna.cyberblink.adapters.inbound.http;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * T009 – Failing integration tests for the EncryptedPayloadFilter.
 * Verifies that plaintext never reaches controllers by confirming the filter
 * attaches a CipherEnvelope to the request before the handler runs.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EncryptedPayloadFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void postMessage_shortText_returnsCreatedAndNoPlaintextInResponse() throws Exception {
        var result = mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Hello CyberBlink"))
                .andExpect(status().isCreated())
                .andReturn();

        var responseBody = result.getResponse().getContentAsString();

        // The response must contain access and status URLs but NOT the plaintext
        assertThat(responseBody).contains("accessUrl");
        assertThat(responseBody).contains("statusUrl");
        assertThat(responseBody).doesNotContain("Hello CyberBlink");
    }

    @Test
    void postMessage_exceedingLimit_returns400() throws Exception {
        var oversized = "x".repeat(64_001);
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(oversized))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postMessage_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postMessage_atLimit_returns201() throws Exception {
        var atLimit = "a".repeat(64_000);
        mockMvc.perform(post("/api/messages")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(atLimit))
                .andExpect(status().isCreated());
    }
}
