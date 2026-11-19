package ipz.onlinelibrary.async;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "library.async")
public record AsyncProperties(
        @DefaultValue("2") int corePoolSize,
        @DefaultValue("4") int maxPoolSize,
        @DefaultValue("10") int queueCapacity,
        @DefaultValue("library-async-") String threadNamePrefix,
        @DefaultValue("3s") Duration awaitTimeout,
        @DefaultValue("1s") Duration simulatedLatency) {
}
