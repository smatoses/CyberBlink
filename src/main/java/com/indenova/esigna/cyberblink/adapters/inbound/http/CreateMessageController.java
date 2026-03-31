package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.CreateMessageUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * T022 – HTTP adapter for US1 sender message creation.
 *
 * <p>The {@link EncryptedPayloadFilter} must have run before this handler; it places the
 * {@link CipherEnvelope} as a request attribute under {@link CipherEnvelope#REQUEST_ATTR}.</p>
 */
@RestController
@RequestMapping("/api/messages")
public class CreateMessageController {

    private final CreateMessageUseCase createMessageUseCase;

    public CreateMessageController(CreateMessageUseCase createMessageUseCase) {
        this.createMessageUseCase = createMessageUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateMessageResponse createMessage(
            @RequestAttribute(name = CipherEnvelope.REQUEST_ATTR, required = false) CipherEnvelope envelope) {
        if (envelope == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Encrypted payload not processed");
        }
        var result = createMessageUseCase.execute(new CreateMessageUseCase.Command(envelope));
        return new CreateMessageResponse(result.accessUrl(), result.statusUrl());
    }

    public record CreateMessageResponse(String accessUrl, String statusUrl) {}
}
