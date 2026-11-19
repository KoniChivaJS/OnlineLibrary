package ipz.onlinelibrary.integration;

import ipz.onlinelibrary.async.AsyncProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@Component
public class ExternalBookInfoClient {

    private static final Logger log = LoggerFactory.getLogger(ExternalBookInfoClient.class);

    private final Duration latency;

    public ExternalBookInfoClient(AsyncProperties properties) {
        this.latency = properties.simulatedLatency();
    }

    @Async
    public CompletableFuture<BookRating> fetchRating(String isbn) {
        requireIsbn(isbn, "rating catalog");
        SimulatedLatency.pause(latency);
        int seed = seed(isbn);
        BookRating rating = new BookRating(3.0 + (seed % 21) / 10.0, 50 + seed % 950);
        log.info("Rating for ISBN {} fetched [thread {}]", isbn, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(rating);
    }

    @Async
    public CompletableFuture<BookOffer> fetchOffer(String isbn) {
        requireIsbn(isbn, "partner bookstore");
        SimulatedLatency.pause(latency);
        int seed = seed(isbn);
        BookOffer offer = new BookOffer(BigDecimal.valueOf(150 + seed % 650).setScale(2), seed % 3 != 0);
        log.info("Offer for ISBN {} fetched [thread {}]", isbn, Thread.currentThread().getName());
        return CompletableFuture.completedFuture(offer);
    }

    private static void requireIsbn(String isbn, String service) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("book has no ISBN, the " + service + " cannot be queried");
        }
    }

    private static int seed(String isbn) {
        return Math.abs(isbn.hashCode() % 10_000);
    }
}
