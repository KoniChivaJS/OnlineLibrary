package ipz.onlinelibrary.service;

import ipz.onlinelibrary.async.AsyncProperties;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookInsightsDto;
import ipz.onlinelibrary.exception.ServiceBusyException;
import ipz.onlinelibrary.integration.BookOffer;
import ipz.onlinelibrary.integration.BookRating;
import ipz.onlinelibrary.integration.ExternalBookInfoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskRejectedException;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the combining, fallback and timeout logic. The async client is
 * mocked with ready-made futures, so no threads or Spring are involved.
 */
class BookInsightsServiceTest {

    private static final String ISBN = "9780451524935";

    private final BookDto book = new BookDto(1L, "1984", ISBN, 1949, null, 1L, "Orwell", null, null);
    private final BookRating rating = new BookRating(4.5, 120);
    private final BookOffer offer = new BookOffer(new BigDecimal("320.00"), true);

    private ExternalBookInfoClient client;
    private BookInsightsService service;

    @BeforeEach
    void setUp() {
        BookService bookService = mock(BookService.class);
        when(bookService.findById(1L)).thenReturn(book);
        client = mock(ExternalBookInfoClient.class);
        service = new BookInsightsService(bookService, client, new AsyncProperties(
                2, 4, 10, "library-async-", Duration.ofMillis(200), Duration.ZERO));
    }

    @Test
    void bothLookupsSucceed_resultsAreCombined() {
        when(client.fetchRating(ISBN)).thenReturn(CompletableFuture.completedFuture(rating));
        when(client.fetchOffer(ISBN)).thenReturn(CompletableFuture.completedFuture(offer));

        BookInsightsDto insights = service.getInsights(1L);

        assertThat(insights.book()).isEqualTo(book);
        assertThat(insights.rating()).isEqualTo(rating);
        assertThat(insights.offer()).isEqualTo(offer);
        assertThat(insights.unavailable()).isEmpty();
    }

    @Test
    void failedLookup_isHandled_requestStillSucceedsWithPartialResult() {
        when(client.fetchRating(ISBN)).thenReturn(CompletableFuture.failedFuture(
                new IllegalStateException("rating catalog returned 500")));
        when(client.fetchOffer(ISBN)).thenReturn(CompletableFuture.completedFuture(offer));

        BookInsightsDto insights = service.getInsights(1L);

        assertThat(insights.rating()).isNull();
        assertThat(insights.offer()).isEqualTo(offer);
        assertThat(insights.unavailable()).containsExactly("rating: rating catalog returned 500");
    }

    @Test
    void hangingLookup_waitIsCutByTimeout() {
        when(client.fetchRating(ISBN)).thenReturn(CompletableFuture.completedFuture(rating));
        when(client.fetchOffer(ISBN)).thenReturn(new CompletableFuture<>()); // never completes

        long start = System.nanoTime();
        BookInsightsDto insights = service.getInsights(1L);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertThat(elapsedMs).isBetween(150L, 1_000L); // waited ~200 ms, not forever
        assertThat(insights.rating()).isEqualTo(rating);
        assertThat(insights.offer()).isNull();
        assertThat(insights.unavailable()).containsExactly("offer: no answer within 200 ms");
    }

    @Test
    void bothLookupsFail_stillReturnsBookWithReasons() {
        when(client.fetchRating(ISBN)).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("a")));
        when(client.fetchOffer(ISBN)).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("b")));

        BookInsightsDto insights = service.getInsights(1L);

        assertThat(insights.book()).isEqualTo(book);
        assertThat(insights.unavailable()).containsExactlyInAnyOrder("rating: a", "offer: b");
    }

    @Test
    void executorRejectsLookup_throwsServiceBusy() {
        when(client.fetchRating(ISBN)).thenThrow(new TaskRejectedException("pool full"));

        assertThatThrownBy(() -> service.getInsights(1L))
                .isInstanceOf(ServiceBusyException.class)
                .hasMessageContaining("Try again");
    }
}
