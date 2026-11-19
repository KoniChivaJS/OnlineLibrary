package ipz.onlinelibrary.async;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.exception.ServiceBusyException;
import ipz.onlinelibrary.integration.ExternalBookInfoClient;
import ipz.onlinelibrary.service.BookInsightsService;
import ipz.onlinelibrary.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Executor deliberately shrunk to 1 thread + 1 queue slot: the third task is
 * rejected. Shows the raw {@link TaskRejectedException} and how
 * {@link BookInsightsService} turns it into a clear "try later" error (503)
 * instead of an accidental 500.
 */
@SpringJUnitConfig(ExecutorOverloadTest.Config.class)
@TestPropertySource(properties = {
        "library.async.core-pool-size=1",
        "library.async.max-pool-size=1",
        "library.async.queue-capacity=1",
        "library.async.simulated-latency=500ms"})
class ExecutorOverloadTest {

    @Configuration
    @Import({AsyncConfig.class, ExternalBookInfoClient.class, BookInsightsService.class})
    static class Config {
        @Bean
        BookService bookService() {
            BookService bookService = mock(BookService.class);
            when(bookService.findById(1L)).thenReturn(
                    new BookDto(1L, "1984", "9780451524935", 1949, null, 1L, "Orwell", null, null));
            return bookService;
        }
    }

    @Autowired
    private ExternalBookInfoClient client;

    @Autowired
    private BookInsightsService insights;

    @Test
    void rawExecutor_rejectsTaskBeyondPoolPlusQueue() throws Exception {
        ThreadPoolTaskExecutor tiny = AsyncConfig.buildExecutor(new AsyncProperties(
                1, 1, 1, "tiny-", Duration.ofSeconds(1), Duration.ZERO));
        tiny.initialize();
        CountDownLatch release = new CountDownLatch(1);
        Runnable blocking = () -> {
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        try {
            tiny.execute(blocking); // occupies the only thread
            tiny.execute(blocking); // occupies the only queue slot

            assertThatThrownBy(() -> tiny.execute(blocking)).isInstanceOf(TaskRejectedException.class);
        } finally {
            release.countDown();
            tiny.shutdown();
        }
    }

    @Test
    void insightsWhenExecutorIsFull_failFastWithTryLater() {
        client.fetchRating("busy-1"); // running on the single thread
        client.fetchOffer("busy-1");  // waiting in the single queue slot

        assertThatThrownBy(() -> insights.getInsights(1L))
                .isInstanceOf(ServiceBusyException.class)
                .hasMessageContaining("Try again in a few seconds")
                .hasCauseInstanceOf(TaskRejectedException.class);
    }
}
