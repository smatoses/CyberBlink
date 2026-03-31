package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.GetMessageStatusUseCase;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageStatusController.class)
class MessageStatusControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean GetMessageStatusUseCase getMessageStatusUseCase;

    @Test
    void getStatus_returnsProjectedStatus() throws Exception {
        when(getMessageStatusUseCase.execute(any())).thenReturn(
                new GetMessageStatusUseCase.Result(MessageStatus.PENDING, Instant.parse("2026-03-31T10:00:00Z"), null, null));

        mockMvc.perform(get("/api/messages/status/status123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}