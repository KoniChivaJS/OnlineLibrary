package ipz.onlinelibrary.integration;

import java.time.Duration;

/** Blocks the current thread for the time a real remote call would take. */
final class SimulatedLatency {

    private SimulatedLatency() {
    }

    static void pause(Duration latency) {
        try {
            Thread.sleep(latency.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the remote system", e);
        }
    }
}
