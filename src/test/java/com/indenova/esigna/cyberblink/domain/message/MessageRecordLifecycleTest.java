package com.indenova.esigna.cyberblink.domain.message;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * T007 – Failing domain tests for MessageRecord lifecycle state transitions.
 */
class MessageRecordLifecycleTest {

    @Test
    void create_validMessage_hasPendingStatus() {
        var msg = MessageRecord.create("locator1", "verifier1", "token1", 100, "contents/2026/03/31/x.bin", "sha256abc");
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.PENDING);
        assertThat(msg.isPending()).isTrue();
        assertThat(msg.getId()).isNotNull();
    }

    @Test
    void create_tooManyCharacters_throwsIllegalArgument() {
        assertThatThrownBy(() ->
                MessageRecord.create("loc", "ver", "tok", 64_001, "path", "cs"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_zeroCharacters_throwsIllegalArgument() {
        assertThatThrownBy(() ->
                MessageRecord.create("loc", "ver", "tok", 0, "path", "cs"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void markDeliveryPrepared_fromPending_setsDeliveryPreparedStatus() {
        var msg = pendingMessage();
        msg.markDeliveryPrepared();
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.DELIVERY_PREPARED);
        assertThat(msg.getPreparedAt()).isNotNull();
    }

    @Test
    void markDeliveryPrepared_fromConsumed_throwsIllegalState() {
        var msg = consumedMessage();
        assertThatThrownBy(msg::markDeliveryPrepared).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void markConsumed_fromDeliveryPrepared_setsConsumedStatus() {
        var msg = pendingMessage();
        msg.markDeliveryPrepared();
        msg.markConsumed();
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.CONSUMED);
        assertThat(msg.getConsumedAt()).isNotNull();
        assertThat(msg.isConsumed()).isTrue();
    }

    @Test
    void markConsumed_fromPending_throwsIllegalState() {
        var msg = pendingMessage();
        assertThatThrownBy(msg::markConsumed).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void markConsumedAfterRetry_fromError_setsConsumedStatus() {
        var msg = pendingMessage();
        msg.markError("DESTRUCTION_FAILED");
        msg.markConsumedAfterRetry();
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.CONSUMED);
        assertThat(msg.getConsumedAt()).isNotNull();
    }

    @Test
    void revertToPending_fromDeliveryPrepared_restoresPendingStatus() {
        var msg = pendingMessage();
        msg.markDeliveryPrepared();
        msg.revertToPending();
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.PENDING);
        assertThat(msg.getPreparedAt()).isNull();
    }

    @Test
    void markError_setsErrorStatus() {
        var msg = pendingMessage();
        msg.markError("STORE_FAILURE");
        assertThat(msg.getStatus()).isEqualTo(MessageStatus.ERROR);
        assertThat(msg.getErrorCode()).isEqualTo("STORE_FAILURE");
        assertThat(msg.isError()).isTrue();
    }

    @Test
    void isAccessible_pendingOrDeliveryPrepared_returnsTrue() {
        var pending = pendingMessage();
        var prepared = pendingMessage();
        prepared.markDeliveryPrepared();

        assertThat(pending.isAccessible()).isTrue();
        assertThat(prepared.isAccessible()).isTrue();
    }

    @Test
    void isAccessible_consumed_returnsFalse() {
        assertThat(consumedMessage().isAccessible()).isFalse();
    }

    // ---- helpers ----

    private static MessageRecord pendingMessage() {
        return MessageRecord.create("locator-" + System.nanoTime(), "verifier", "token",
                50, "contents/2026/03/31/test.bin", "checksum-abc");
    }

    private static MessageRecord consumedMessage() {
        var m = pendingMessage();
        m.markDeliveryPrepared();
        m.markConsumed();
        return m;
    }
}
