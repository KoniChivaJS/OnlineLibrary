package ipz.onlinelibrary.integration;

import ipz.onlinelibrary.async.AsyncProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The simulated remote clients called directly (no proxy, so synchronously)
 * with zero latency.
 */
class SimulatedClientsTest {

    private final AsyncProperties noLatency = new AsyncProperties(
            1, 1, 1, "t-", Duration.ofSeconds(1), Duration.ZERO);
    private final ExternalBookInfoClient client = new ExternalBookInfoClient(noLatency);

    @Test
    void rating_isDeterministicAndInRange() {
        BookRating first = client.fetchRating("9780451524935").join();
        BookRating second = client.fetchRating("9780451524935").join();

        assertThat(first).isEqualTo(second);
        assertThat(first.averageRating()).isBetween(3.0, 5.0);
        assertThat(first.ratingsCount()).isBetween(50, 999);
    }

    @Test
    void offer_hasPositivePrice() {
        BookOffer offer = client.fetchOffer("9780547928227").join();

        assertThat(offer.priceUah()).isBetween(new BigDecimal("150.00"), new BigDecimal("799.00"));
    }

    @Test
    void lookupWithoutIsbn_isRejectedWithReason() {
        assertThatThrownBy(() -> client.fetchOffer(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("book has no ISBN, the partner bookstore cannot be queried");
    }

    @Test
    void mailClient_sendsWithoutError() {
        assertThatCode(() -> new MailClient(noLatency).send("a@b.c", "subject", "body"))
                .doesNotThrowAnyException();
    }
}
