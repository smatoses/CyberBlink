package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.GetMessageStatusUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/messages")
public class MessageStatusController {

    private final GetMessageStatusUseCase getMessageStatusUseCase;

    public MessageStatusController(GetMessageStatusUseCase getMessageStatusUseCase) {
        this.getMessageStatusUseCase = getMessageStatusUseCase;
    }

    @GetMapping("/status/{statusToken}")
    public MessageStatusResponse getStatus(@PathVariable String statusToken) {
        try {
            var result = getMessageStatusUseCase.execute(new GetMessageStatusUseCase.Command(statusToken));
            return new MessageStatusResponse(result.status(), result.createdAt(), result.consumedAt(), result.errorCode());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    public record MessageStatusResponse(com.indenova.esigna.cyberblink.domain.message.MessageStatus status,
                                        java.time.Instant createdAt,
                                        java.time.Instant consumedAt,
                                        String errorCode) {}
}