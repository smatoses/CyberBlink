package com.indenova.esigna.cyberblink.adapters.inbound.http;

/**
 * Encrypted envelope produced by the edge filter and stored as a request attribute.
 * Carries IV + ciphertext (with appended 16-byte GCM tag) and the raw key bytes
 * so the controller can include the key in the AccessLink fragment.
 *
 * <p>The key is kept here only transiently (in JVM memory for the duration of the HTTP request)
 * and is never persisted. Only the key verifier is stored server-side.</p>
 */
public record CipherEnvelope(
        byte[] key,
        byte[] iv,
        byte[] ciphertext,
        String checksum,
        String algorithm,
        int plaintextCharCount
) {
    /** Request attribute name under which this record is stored. */
    public static final String REQUEST_ATTR = "cyberblink.cipher.envelope";
}
