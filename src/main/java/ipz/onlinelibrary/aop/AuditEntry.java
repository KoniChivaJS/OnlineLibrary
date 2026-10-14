package ipz.onlinelibrary.aop;

import java.time.Instant;

public record AuditEntry(Instant timestamp, String user, String action, String details) {
}
