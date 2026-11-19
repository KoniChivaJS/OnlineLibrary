package ipz.onlinelibrary.integration;

import ipz.onlinelibrary.async.AsyncProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Stand-in for an SMTP client: delivering one message blocks the calling
 * thread for {@code library.async.simulated-latency} (about a second).
 */
@Component
public class MailClient {

    private static final Logger log = LoggerFactory.getLogger(MailClient.class);

    private final Duration latency;

    public MailClient(AsyncProperties properties) {
        this.latency = properties.simulatedLatency();
    }

    public void send(String to, String subject, String body) {
        SimulatedLatency.pause(latency);
        log.info("Email sent to {}: \"{}\" [thread {}]", to, subject, Thread.currentThread().getName());
    }
}
