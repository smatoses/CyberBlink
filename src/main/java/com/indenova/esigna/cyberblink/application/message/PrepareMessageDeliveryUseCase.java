package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import com.indenova.esigna.cyberblink.domain.message.DeliverySession;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.DeliverySessionRepository;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class PrepareMessageDeliveryUseCase {

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final String ACCESS_LABEL = "cyberblink-verifier";
    private static final String ENVELOPE_FORMAT_VERSION = "1";
    private static final String ENVELOPE_ALGORITHM = "AES/GCM/NoPadding";
    private static final long DELIVERY_SESSION_TTL_SECONDS = 15 * 60;

    private final MessageRepository messageRepository;
    private final ContentStore contentStore;
    private final DeliverySessionRepository deliverySessionRepository;
    private final AuditLogger auditLogger;

    public PrepareMessageDeliveryUseCase(MessageRepository messageRepository,
                                        ContentStore contentStore,
                                        DeliverySessionRepository deliverySessionRepository,
                                        AuditLogger auditLogger) {
        this.messageRepository = messageRepository;
        this.contentStore = contentStore;
        this.deliverySessionRepository = deliverySessionRepository;
        this.auditLogger = auditLogger;
    }

    public Result execute(Command command) {
        MessageRecord record = messageRepository.findByAccessLocator(command.locator())
                .orElseThrow(() -> new IllegalArgumentException("Unknown access locator"));

        byte[] accessKeyBytes = decodeAccessKey(command.accessKey());

        if (!record.getAccessKeyVerifier().equals(hashAccessKey(accessKeyBytes))) {
            throw new IllegalArgumentException("Invalid access key");
        }

        deliverySessionRepository.findOpenByMessageId(record.getId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("Delivery already in progress");
                });

        byte[] stored = contentStore.load(record.getStoragePath());
        if (stored.length < 12) {
            throw new IllegalStateException("Stored cipher content is invalid");
        }

        byte[] iv = new byte[12];
        byte[] ciphertext = new byte[stored.length - 12];
        System.arraycopy(stored, 0, iv, 0, 12);
        System.arraycopy(stored, 12, ciphertext, 0, ciphertext.length);

        String ackToken = UUID.randomUUID().toString();
        DeliverySession session = DeliverySession.open(
                record.getId(),
                hashAckToken(ackToken),
                Instant.now().plusSeconds(DELIVERY_SESSION_TTL_SECONDS));

        record.markDeliveryPrepared();
        messageRepository.save(record);
        deliverySessionRepository.save(session);
        auditLogger.log(record.getId(), AuditEventType.DELIVERY_PREPARED, "deliveryId=" + session.getId());

        return new Result(
                session.getId(),
                ackToken,
                new CipherEnvelopeResponse(
                        ENVELOPE_FORMAT_VERSION,
                        ENVELOPE_ALGORITHM,
                        Base64.getEncoder().encodeToString(ciphertext),
                        Base64.getEncoder().encodeToString(iv),
                        null));
    }

    public static String hashAccessKey(byte[] accessKey) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(accessKey, HMAC_ALGO));
            byte[] digest = mac.doFinal(ACCESS_LABEL.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot hash access key", e);
        }
    }

    public static String hashAckToken(String ackToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(ackToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Cannot hash ack token", e);
        }
    }

    private byte[] decodeAccessKey(String accessKey) {
        try {
            return Base64.getUrlDecoder().decode(accessKey);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid access key", exception);
        }
    }

    public record Command(String locator, String accessKey) {}

    public record Result(UUID deliveryId, String ackToken, CipherEnvelopeResponse envelope) {}

    public record CipherEnvelopeResponse(String formatVersion,
                                         String algorithm,
                                         String ciphertextBase64,
                                         String ivBase64,
                                         String aadBase64) {}
}