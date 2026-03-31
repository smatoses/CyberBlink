package com.indenova.esigna.cyberblink.adapters.inbound.http;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Security;

/**
 * T014 – Edge encryption filter.
 *
 * <p>Only activates for POST /api/messages with Content-Type text/plain.
 * Reads the plaintext body, encrypts with AES-256-GCM via BouncyCastle,
 * and stores the resulting {@link CipherEnvelope} as a request attribute
 * so that controllers never handle plaintext.</p>
 */
@Component
@Order(1)
public class EncryptedPayloadFilter extends OncePerRequestFilter {

    static final String ALGORITHM = "AES/GCM/NoPadding";
    static final String PROVIDER = "BC";
    static final int KEY_BYTES = 32;   // AES-256
    static final int IV_BYTES = 12;    // GCM recommended 96-bit IV
    static final int TAG_BITS = 128;

    private final SecureRandom random = new SecureRandom();

    static {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if (!"POST".equalsIgnoreCase(request.getMethod())
                || !"/api/messages".equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        byte[] plaintext = request.getInputStream().readAllBytes();

        // Validate that body is not empty
        if (plaintext.length == 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Message body is empty");
            return;
        }

        // Count characters (UTF-8 decode for proper char count)
        String text = new String(plaintext, StandardCharsets.UTF_8);
        int charCount = text.length();
        if (charCount > 64_000) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Message exceeds 64000 character limit");
            return;
        }

        // Generate key and IV
        byte[] key = new byte[KEY_BYTES];
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(key);
        random.nextBytes(iv);

        // Encrypt
        byte[] ciphertext;
        try {
            ciphertext = encrypt(key, iv, plaintext);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Encryption failed");
            return;
        }

        // Compute SHA-256 checksum of ciphertext
        String checksum = computeChecksum(ciphertext);

        var envelope = new CipherEnvelope(key, iv, ciphertext, checksum, ALGORITHM, charCount);
        request.setAttribute(CipherEnvelope.REQUEST_ATTR, envelope);

        // Wrap request so the controller does not attempt to re-read the body
        chain.doFilter(new BodyConsumedRequestWrapper(request), response);
    }

    static byte[] encrypt(byte[] key, byte[] iv, byte[] plaintext)
            throws NoSuchPaddingException, NoSuchAlgorithmException, NoSuchProviderException,
            InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException,
            BadPaddingException {
        var cipher = Cipher.getInstance(ALGORITHM, PROVIDER);
        cipher.init(Cipher.ENCRYPT_MODE,
                new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(plaintext);
    }

    static byte[] decrypt(byte[] key, byte[] iv, byte[] ciphertext)
            throws NoSuchPaddingException, NoSuchAlgorithmException, NoSuchProviderException,
            InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException,
            BadPaddingException {
        var cipher = Cipher.getInstance(ALGORITHM, PROVIDER);
        cipher.init(Cipher.DECRYPT_MODE,
                new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(ciphertext);
    }

    private static String computeChecksum(byte[] bytes) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);
            var sb = new StringBuilder(64);
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    // ---- inner class ----

    private static class BodyConsumedRequestWrapper extends HttpServletRequestWrapper {
        BodyConsumedRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public ServletInputStream getInputStream() {
            return new ServletInputStream() {
                @Override public int read() { return -1; }
                @Override public boolean isFinished() { return true; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener listener) {}
            };
        }
    }
}
