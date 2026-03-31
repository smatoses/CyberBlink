package com.indenova.esigna.cyberblink.adapters.outbound.persistence;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.MessageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "message_record")
@Getter
@Setter
@NoArgsConstructor
public class MessageRecordEntity {

    @Id
    @Column(columnDefinition = "VARCHAR(36)")
    private String id;

    @Column(nullable = false, unique = true)
    private String accessLocator;

    @Column(nullable = false)
    private String accessKeyVerifier;

    @Column(nullable = false, unique = true)
    private String statusToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageStatus status;

    @Column(nullable = false)
    private int characterCount;

    @Column(nullable = false)
    private String storagePath;

    @Column(nullable = false)
    private String checksum;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant preparedAt;
    private Instant consumedAt;
    private String errorCode;

    public static MessageRecordEntity fromDomain(MessageRecord record) {
        var entity = new MessageRecordEntity();
        entity.id = record.getId().toString();
        entity.accessLocator = record.getAccessLocator();
        entity.accessKeyVerifier = record.getAccessKeyVerifier();
        entity.statusToken = record.getStatusToken();
        entity.status = record.getStatus();
        entity.characterCount = record.getCharacterCount();
        entity.storagePath = record.getStoragePath();
        entity.checksum = record.getChecksum();
        entity.createdAt = record.getCreatedAt();
        entity.preparedAt = record.getPreparedAt();
        entity.consumedAt = record.getConsumedAt();
        entity.errorCode = record.getErrorCode();
        return entity;
    }

    public MessageRecord toDomain() {
        return MessageRecord.reconstitute(
                UUID.fromString(id), accessLocator, accessKeyVerifier,
                statusToken, status, characterCount, storagePath, checksum,
                createdAt, preparedAt, consumedAt, errorCode);
    }
}
