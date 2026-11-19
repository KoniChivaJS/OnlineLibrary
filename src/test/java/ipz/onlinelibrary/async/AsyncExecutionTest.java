package ipz.onlinelibrary.async;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.integration.BookOffer;
import ipz.onlinelibrary.integration.BookRating;
import ipz.onlinelibrary.integration.ExternalBookInfoClient;
import ipz.onlinelibrary.integration.MailClient;
import ipz.onlinelibrary.notification.BookNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

/**
 * Real {@code @Async} behaviour on the application's executor: Spring proxies,
 * {@link AsyncConfig} and the production async beans in a minimal context (no
 * database, no Boot). Each simulated remote call takes 400 ms.
 */
@SpringJUnitConfig(AsyncExecutionTest.Config.class)
@TestPropertySource(properties = "library.async.simulated-latency=400ms")
class AsyncExecutionTest {

    private static final long LATENCY_MS = 400;

    @Configuration
    @Import({AsyncConfig.class, BookNotificationService.class, ExternalBookInfoClient.class})
    static class Config {
        @Bean
        RecordingMailClient mailClient(AsyncProperties properties) {
            return new RecordingMailClient(properties);
        }
    }

    /** Real (slow) mail client that also records which thread sent each email. */
    static class RecordingMailClient extends MailClient {
        final List<String> senderThreads = new CopyOnWriteArrayList<>();
        volatile RuntimeException failure;

        RecordingMailClient(AsyncProperties properties) {
            super(properties);
        }

        @Override
        public void send(String to, String subject, String body) {
            if (failure != null) {
                throw failure;
            }
            super.send(to, subject, body);
            senderThreads.add(Thread.currentThread().getName());
        }
    }

    @Autowired
    private BookNotificationService notifications;

    @Autowired
    private ExternalBookInfoClient client;

    @Autowired
    private RecordingMailClient mailClient;

    @Autowired
    private ThreadPoolTaskExecutor libraryExecutor;

    private final BookDto book = new BookDto(1L, "1984", "9780451524935", 1949, null, 1L, "Orwell", null, null);

    @BeforeEach
    void reset() {
        mailClient.senderThreads.clear();
        mailClient.failure = null;
    }

    // Scenario: the slow method no longer blocks the caller
    @Test
    void fireAndForget_returnsBeforeEmailIsSent_andSendsLaterOnLibraryThread() {
        long start = System.nanoTime();

        notifications.announceNewBookAsync(book);

        assertThat(elapsedMs(start)).isLessThan(LATENCY_MS / 2);
        assertThat(mailClient.senderThreads).isEmpty(); // still being sent
        await().atMost(Duration.ofSeconds(2)).until(() -> mailClient.senderThreads.size() == 1);
        assertThat(mailClient.senderThreads.get(0)).startsWith("library-async-");
    }

    // Scenario: the executor is the explicit bounded one
    @Test
    void asyncMethods_runOnTheConfiguredExecutor() throws Exception {
        assertThat(AopUtils.isAopProxy(client)).isTrue();
        assertThat(libraryExecutor.getThreadNamePrefix()).isEqualTo("library-async-");
        long completedBefore = libraryExecutor.getThreadPoolExecutor().getCompletedTaskCount();

        client.fetchRating("9780451524935").get(2, TimeUnit.SECONDS);

        await().atMost(Duration.ofSeconds(1)).until(() ->
                libraryExecutor.getThreadPoolExecutor().getCompletedTaskCount() == completedBefore + 1);
    }

    // Scenario: two independent calls really run at the same time
    @Test
    void twoIndependentLookups_runConcurrently_andAreCombined() throws Exception {
        long start = System.nanoTime();

        CompletableFuture<BookRating> rating = client.fetchRating("9780451524935");
        CompletableFuture<BookOffer> offer = client.fetchOffer("9780451524935");

        assertThat(elapsedMs(start)).isLessThan(LATENCY_MS / 2); // both started without waiting
        assertThat(rating).isNotDone();
        assertThat(offer).isNotDone();

        String combined = rating
                .thenCombine(offer, (r, o) -> r.averageRating() + " / " + o.priceUah())
                .get(2, TimeUnit.SECONDS);

        long totalMs = elapsedMs(start);
        assertThat(combined).contains(" / ");
        assertThat(totalMs)
                .as("one call takes %d ms; sequential calls would take >= %d ms", LATENCY_MS, 2 * LATENCY_MS)
                .isLessThan(2 * LATENCY_MS - 100);
    }

    // Scenario: a failing @Async void method is reported, not swallowed
    @Test
    void failingFireAndForget_doesNotReachCaller_butIsLoggedByUncaughtHandler() {
        Logger logger = (Logger) LoggerFactory.getLogger(LoggingAsyncUncaughtExceptionHandler.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        mailClient.failure = new IllegalStateException("SMTP server unreachable");
        try {
            notifications.announceNewBookAsync(book); // no exception for the caller

            await().atMost(Duration.ofSeconds(2)).until(() -> !appender.list.isEmpty());
        } finally {
            logger.detachAppender(appender);
        }

        ILoggingEvent event = appender.list.get(0);
        assertThat(event.getLevel()).isEqualTo(Level.ERROR);
        assertThat(event.getFormattedMessage())
                .contains("BookNotificationService.announceNewBookAsync")
                .contains("SMTP server unreachable");
    }

    // Failure of an @Async method returning CompletableFuture travels inside the future
    @Test
    void failingLookup_completesFutureExceptionally() {
        CompletableFuture<BookRating> rating = client.fetchRating(null);

        assertThatThrownBy(() -> rating.get(2, TimeUnit.SECONDS))
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("book has no ISBN");
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
