package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.AcknowledgeMessageDeliveryUseCase;
import com.indenova.esigna.cyberblink.application.message.PrepareMessageDeliveryUseCase;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/access")
public class MessageAccessController {

    private final MessageRepository messageRepository;
    private final PrepareMessageDeliveryUseCase prepareMessageDeliveryUseCase;
    private final AcknowledgeMessageDeliveryUseCase acknowledgeMessageDeliveryUseCase;

    public MessageAccessController(MessageRepository messageRepository,
                                   PrepareMessageDeliveryUseCase prepareMessageDeliveryUseCase,
                                   AcknowledgeMessageDeliveryUseCase acknowledgeMessageDeliveryUseCase) {
        this.messageRepository = messageRepository;
        this.prepareMessageDeliveryUseCase = prepareMessageDeliveryUseCase;
        this.acknowledgeMessageDeliveryUseCase = acknowledgeMessageDeliveryUseCase;
    }

    @GetMapping("/{locator}")
    public AccessWarningResponse warning(@PathVariable String locator) {
        MessageRecord record = messageRepository.findByAccessLocator(locator)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!record.isAccessible()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        String warning = record.getStatus() == MessageStatus.DELIVERY_PREPARED
                ? "Este mensaje ya fue preparado. Si lo continúas, se consumirá."
                : "Este mensaje se destruirá después de que lo aceptes y confirmes la recepción.";

        return new AccessWarningResponse(MessageStatus.PENDING, warning, true, true);
    }

    @PostMapping("/{locator}/prepare")
    public PrepareMessageDeliveryUseCase.Result prepare(@PathVariable String locator,
                                                        @RequestBody PrepareRequest request) {
        return prepareMessageDeliveryUseCase.execute(new PrepareMessageDeliveryUseCase.Command(locator, request.accessKey()));
    }

    @PostMapping("/{locator}/ack")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ack(@PathVariable String locator,
                    @RequestBody AckRequest request) {
        acknowledgeMessageDeliveryUseCase.execute(new AcknowledgeMessageDeliveryUseCase.Command(
                locator, UUID.fromString(request.deliveryId()), request.ackToken()));
    }

    public record AccessWarningResponse(MessageStatus status, String warning, boolean canCancel, boolean canAccept) {}

    public record PrepareRequest(String accessKey) {}

    public record AckRequest(String deliveryId, String ackToken) {}
}