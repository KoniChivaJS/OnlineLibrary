package ipz.onlinelibrary.aop;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AuditTrailTest {

    private final AuditTrail trail = new AuditTrail();

    @Test
    void recent_returnsNewestFirst() {
        trail.record(entry("FIRST"));
        trail.record(entry("SECOND"));

        assertThat(trail.recent()).extracting(AuditEntry::action).containsExactly("SECOND", "FIRST");
        assertThat(trail.totalRecorded()).isEqualTo(2);
    }

    @Test
    void keepsOnlyLatestEntries_butCountsAll() {
        for (int i = 0; i < AuditTrail.CAPACITY + 5; i++) {
            trail.record(entry("A" + i));
        }

        assertThat(trail.recent()).hasSize(AuditTrail.CAPACITY);
        assertThat(trail.recent().get(0).action()).isEqualTo("A" + (AuditTrail.CAPACITY + 4));
        assertThat(trail.totalRecorded()).isEqualTo(AuditTrail.CAPACITY + 5);
    }

    private static AuditEntry entry(String action) {
        return new AuditEntry(Instant.now(), "admin", action, "details");
    }
}
