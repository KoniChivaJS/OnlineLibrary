package ipz.onlinelibrary.aop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AuditTrail {

    static final int CAPACITY = 100;

    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    private final Deque<AuditEntry> entries = new ConcurrentLinkedDeque<>();
    private final AtomicLong totalRecorded = new AtomicLong();

    public void record(AuditEntry entry) {
        log.info("{} by {}: {}", entry.action(), entry.user(), entry.details());
        entries.addFirst(entry);
        totalRecorded.incrementAndGet();
        while (entries.size() > CAPACITY) {
            entries.pollLast();
        }
    }

    public long totalRecorded() {
        return totalRecorded.get();
    }

    public List<AuditEntry> recent() {
        return List.copyOf(entries);
    }
}
