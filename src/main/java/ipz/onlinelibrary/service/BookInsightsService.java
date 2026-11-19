package ipz.onlinelibrary.service;

import ipz.onlinelibrary.async.AsyncProperties;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookInsightsDto;
import ipz.onlinelibrary.exception.ServiceBusyException;
import ipz.onlinelibrary.integration.BookOffer;
import ipz.onlinelibrary.integration.BookRating;
import ipz.onlinelibrary.integration.ExternalBookInfoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class BookInsightsService {

    private static final Logger log = LoggerFactory.getLogger(BookInsightsService.class);

    private final BookService bookService;
    private final ExternalBookInfoClient client;
    private final Duration awaitTimeout;

    public BookInsightsService(BookService bookService, ExternalBookInfoClient client, AsyncProperties properties) {
        this.bookService = bookService;
        this.client = client;
        this.awaitTimeout = properties.awaitTimeout();
    }

    public BookInsightsDto getInsights(Long bookId) {
        long start = System.nanoTime();
        BookDto book = bookService.findById(bookId);

        CompletableFuture<BookRating> rating;
        CompletableFuture<BookOffer> offer;
        try {
            rating = client.fetchRating(book.isbn());
            offer = client.fetchOffer(book.isbn());
        } catch (TaskRejectedException e) {
            // Overload decision: answer "try later" (503) at once instead of queueing without bound.
            throw new ServiceBusyException(
                    "Book insights are temporarily unavailable: too many lookups in progress. "
                            + "Try again in a few seconds.", e);
        }

        List<String> unavailable = new CopyOnWriteArrayList<>();
        return withFallback(rating, "rating", unavailable)
                .thenCombine(withFallback(offer, "offer", unavailable),
                        (r, o) -> new BookInsightsDto(book, r, o, List.copyOf(unavailable), elapsedMs(start)))
                .join(); // bounded: each input completes within awaitTimeout and never fails
    }

    /** Time-boxes a lookup and turns any failure into {@code null} plus a reason. */
    private <T> CompletableFuture<T> withFallback(CompletableFuture<T> lookup, String part, List<String> unavailable) {
        return lookup
                .orTimeout(awaitTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .handle((value, error) -> {
                    if (error == null) {
                        return value;
                    }
                    Throwable cause = error instanceof CompletionException && error.getCause() != null
                            ? error.getCause() : error;
                    String reason = cause instanceof TimeoutException
                            ? "no answer within " + awaitTimeout.toMillis() + " ms"
                            : cause.getMessage();
                    log.warn("Book insights: {} unavailable ({})", part, reason);
                    unavailable.add(part + ": " + reason);
                    return null;
                });
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
