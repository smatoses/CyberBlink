package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class GetMessageStatusUseCase {

    private final MessageRepository messageRepository;

    public GetMessageStatusUseCase(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public Result execute(Command command) {
        MessageRecord record = messageRepository.findByStatusToken(command.statusToken())
                .orElseThrow(() -> new IllegalArgumentException("Unknown status token"));

        MessageStatus projectedStatus = projectStatus(record);
        return new Result(projectedStatus, record.getCreatedAt(), record.getConsumedAt(), record.getErrorCode());
    }

    private MessageStatus projectStatus(MessageRecord record) {
        if (record.getStatus() == MessageStatus.DELIVERY_PREPARED) {
            return MessageStatus.PENDING;
        }
        return record.getStatus();
    }

    public record Command(String statusToken) {}

    public record Result(MessageStatus status, Instant createdAt, Instant consumedAt, String errorCode) {}
}