package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.CreateMessageUseCase;
import com.indenova.esigna.cyberblink.application.message.CreateMessageUseCase.Command;
import com.indenova.esigna.cyberblink.application.message.CreateMessageUseCase.Result;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * T018 – Contract test for POST /api/messages.
 * RED phase: verifies expected HTTP contract before implementation.
 */
@WebMvcTest(CreateMessageController.class)
class CreateMessageControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CreateMessageUseCase createMessageUseCase;

    @Test
    void postMessage_withValidPayload_returns201WithLinks() throws Exception {
        byte[] fakeKey = new byte[32];
        byte[] fakeIv = new byte[12];
        byte[] fakeCiphertext = new byte[64];
        var envelope = new CipherEnvelope(fakeKey, fakeIv, fakeCiphertext,
                "abc123", "AES/GCM/NoPadding", 100);
        var result = new Result(
                "/access/LOC123#k=" + Base64.getUrlEncoder().withoutPadding().encodeToString(fakeKey),
                "/status/STATUS456"
        );
        when(createMessageUseCase.execute(any(Command.class))).thenReturn(result);

        mockMvc.perform(
                        post("/api/messages")
                                .contentType("application/json")
                                .content("\"hello world\"")
                                .requestAttr(CipherEnvelope.REQUEST_ATTR, envelope)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessUrl").isString())
                .andExpect(jsonPath("$.statusUrl").value("/status/STATUS456"));
    }

    @Test
    void postMessage_withValidPayload_respondsWithAccessAndStatusUrl() throws Exception {
        byte[] fakeKey = new byte[32];
        byte[] fakeIv = new byte[12];
        byte[] fakeCiphertext = new byte[64];
        var envelope = new CipherEnvelope(fakeKey, fakeIv, fakeCiphertext,
                "check99", "AES/GCM/NoPadding", 50);
        var result = new Result("/access/ABCDEF#k=someBase64", "/status/TOKEN789");
        when(createMessageUseCase.execute(any(Command.class))).thenReturn(result);

        mockMvc.perform(
                        post("/api/messages")
                                .contentType("application/json")
                                .content("\"second test payload\"")
                                .requestAttr(CipherEnvelope.REQUEST_ATTR, envelope)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessUrl").value("/access/ABCDEF#k=someBase64"))
                .andExpect(jsonPath("$.statusUrl").value("/status/TOKEN789"));
    }
}
