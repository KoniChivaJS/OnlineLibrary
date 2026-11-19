package ipz.onlinelibrary.dto;

import ipz.onlinelibrary.integration.BookOffer;
import ipz.onlinelibrary.integration.BookRating;

import java.util.List;

/**
 * A book plus data from two external services. {@code rating} or {@code offer}
 * is {@code null} when that lookup failed or timed out; {@code unavailable}
 * says which one and why.
 */
public record BookInsightsDto(
        BookDto book,
        BookRating rating,
        BookOffer offer,
        List<String> unavailable,
        long elapsedMs) {
}
