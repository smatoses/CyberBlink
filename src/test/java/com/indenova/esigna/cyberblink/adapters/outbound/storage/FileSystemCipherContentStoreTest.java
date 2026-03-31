package com.indenova.esigna.cyberblink.adapters.outbound.storage;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * T008 – Failing adapter tests for date-sharded filesystem storage.
 */
class FileSystemCipherContentStoreTest {

    private FileSystemCipherContentStore store() {
        return new FileSystemCipherContentStore("target/contents");
    }

    @Test
    void store_createsFileShadedByDate() {
        var store = store();
        var id = UUID.randomUUID();
        var date = Instant.parse("2026-03-31T10:00:00Z");
        var iv = new byte[12];
        var ciphertext = "hello encrypted".getBytes();

        var path = store.store(id, date, iv, ciphertext);

        assertThat(path).startsWith("target/contents/2026/03/31/");
        assertThat(path).endsWith(".bin");
        assertThat(store.exists(path)).isTrue();
    }

    @Test
    void load_returnsStoredBytes() {
        var store = store();
        var id = UUID.randomUUID();
        var date = Instant.parse("2026-06-15T12:00:00Z");
        var iv = new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        var ciphertext = new byte[]{20, 21, 22, 23};

        var path = store.store(id, date, iv, ciphertext);
        var loaded = store.load(path);

        // The stored format is: iv (12 bytes) + ciphertext
        assertThat(loaded).hasSize(iv.length + ciphertext.length);
        assertThat(loaded).startsWith(iv);
    }

    @Test
    void delete_removesFile() {
        var store = store();
        var id = UUID.randomUUID();
        var date = Instant.now();
        var path = store.store(id, date, new byte[12], new byte[8]);

        assertThat(store.exists(path)).isTrue();
        store.delete(path);
        assertThat(store.exists(path)).isFalse();
    }

    @Test
    void exists_nonExistentPath_returnsFalse() {
        assertThat(store().exists("target/contents/2026/01/01/nonexistent.bin")).isFalse();
    }

    @Test
    void store_differentDates_usesDifferentShards() {
        var store = store();
        var id1 = UUID.randomUUID();
        var id2 = UUID.randomUUID();

        var date1 = Instant.parse("2026-03-31T00:00:00Z");
        var date2 = Instant.parse("2026-04-01T00:00:00Z");

        var path1 = store.store(id1, date1, new byte[12], new byte[8]);
        var path2 = store.store(id2, date2, new byte[12], new byte[8]);

        var zdt1 = ZonedDateTime.ofInstant(date1, ZoneOffset.UTC);
        var zdt2 = ZonedDateTime.ofInstant(date2, ZoneOffset.UTC);

        assertThat(path1).contains(String.format("/%04d/%02d/%02d/", zdt1.getYear(), zdt1.getMonthValue(), zdt1.getDayOfMonth()));
        assertThat(path2).contains(String.format("/%04d/%02d/%02d/", zdt2.getYear(), zdt2.getMonthValue(), zdt2.getDayOfMonth()));
        assertThat(path1).isNotEqualTo(path2);
    }
}
