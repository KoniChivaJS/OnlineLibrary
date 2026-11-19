package ipz.onlinelibrary.async;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Duration;
import java.util.concurrent.ThreadPoolExecutor;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncConfigTest {

    private final AsyncConfig config = new AsyncConfig(new AsyncProperties(
            2, 4, 10, "library-async-", Duration.ofSeconds(3), Duration.ofSeconds(1)));

    @Test
    void executorHasExplicitBoundsAndThreadPrefix() {
        ThreadPoolTaskExecutor executor = config.libraryExecutor();

        assertThat(executor.getCorePoolSize()).isEqualTo(2);
        assertThat(executor.getMaxPoolSize()).isEqualTo(4);
        assertThat(executor.getQueueCapacity()).isEqualTo(10);
        assertThat(executor.getThreadNamePrefix()).isEqualTo("library-async-");
    }

    @Test
    void overloadPolicyIsAbort_soCallersSeeTaskRejectedException() {
        ThreadPoolTaskExecutor executor = config.libraryExecutor();
        executor.initialize();
        try {
            assertThat(executor.getThreadPoolExecutor().getRejectedExecutionHandler())
                    .isInstanceOf(ThreadPoolExecutor.AbortPolicy.class);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void asyncDefaultsPointToOwnExecutorAndLoggingHandler() {
        assertThat(config.getAsyncExecutor()).isInstanceOf(ThreadPoolTaskExecutor.class);
        assertThat(config.getAsyncUncaughtExceptionHandler())
                .isInstanceOf(LoggingAsyncUncaughtExceptionHandler.class);
    }
}
