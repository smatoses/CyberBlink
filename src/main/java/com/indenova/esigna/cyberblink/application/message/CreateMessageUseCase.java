package com.indenova.esigna.cyberblink.application.message;

import com.indenova.esigna.cyberblink.adapters.inbound.http.CipherEnvelope;
import com.indenova.esigna.cyberblink.domain.message.AuditEventType;
import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import com.indenova.esigna.cyberblink.domain.message.port.AuditLogger;
import com.indenova.esigna.cyberblink.domain.message.port.ContentStore;
import com.indenova.esigna.cyberblink.domain.message.port.MessageRepository;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * T021 – Application use case: create an ephemeral encrypted message.
 *
 * <p>Receives the already-encrypted {@link CipherEnvelope} from the edge filter and:
 * <ol>
 *   <li>Stores the IV+ciphertext on the filesystem.</li>
 *   <li>Derives an HMAC-SHA256 key-verifier from the raw key (never persists the raw key).</li>
 *   <li>Persists a {@link MessageRecord} referencing the storage path, locator, verifier and status token.</li>
 *   <li>Logs a MESSAGE_CREATED audit event.</li>
 *   <li>Returns the access URL (with the raw key in the fragment) and status URL for the caller.</li>
 * </ol>
 * </p>
 */
@Service
public class CreateMessageUseCase {

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final String HMAC_LABEL = "cyberblink-verifier";

    private final MessageRepository messageRepository;
    private final ContentStore contentStore;
    private final AuditLogger auditLogger;

    public CreateMessageUseCase(MessageRepository messageRepository,
                                ContentStore contentStore,
                                AuditLogger auditLogger) {
        this.messageRepository = messageRepository;
        this.contentStore = contentStore;
        this.auditLogger = auditLogger;
    }

    public Result execute(Command command) {
        CipherEnvelope envelope = command.envelope();

        // Generate stable identifiers
        String accessLocator = UUID.randomUUID().toString().replace("-", "");
        String statusToken = UUID.randomUUID().toString().replace("-", "");

        // Derive key verifier (HMAC-SHA256 of the raw key, keyed with a label)
        String accessKeyVerifier = deriveVerifier(envelope.key());

        // Create domain record first to get the UUID
        MessageRecord record = MessageRecord.create(
                accessLocator,
                accessKeyVerifier,
                statusToken,
                envelope.plaintextCharCount(),
                "pending-storage", // temporary placeholder
                envelope.checksum()
        );

        // Persist encrypted content using the record's UUID as filename
        Instant now = Instant.now();
        String storagePath = contentStore.store(record.getId(), now, envelope.iv(), envelope.ciphertext());

        // Reconstitute with the real storage path
        record = MessageRecord.reconstitute(
                record.getId(),
                accessLocator,
                accessKeyVerifier,
                statusToken,
                com.indenova.esigna.cyberblink.domain.message.MessageStatus.PENDING,
                envelope.plaintextCharCount(),
                storagePath,
                envelope.checksum(),
                record.getCreatedAt(),
                null, null, null
        );

        messageRepository.save(record);
        auditLogger.log(record.getId(), AuditEventType.MESSAGE_CREATED, "chars=" + envelope.plaintextCharCount());

        // Build URLs — raw key goes in the fragment (never sent to the server on access calls)
        String encodedKey = Base64.getUrlEncoder().withoutPadding().encodeToString(envelope.key());
        String accessUrl = "/access/" + accessLocator + "#k=" + encodedKey;
        String statusUrl = "/status/" + statusToken;

        return new Result(accessUrl, statusUrl);
    }

    private String deriveVerifier(byte[] key) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(key, HMAC_ALGO));
            byte[] digest = mac.doFinal(HMAC_LABEL.getBytes());
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Cannot compute key verifier", e);
        }
    }

    // ---- Records ----

    public record Command(CipherEnvelope envelope) {}

    public record Result(String accessUrl, String statusUrl) {}
}
