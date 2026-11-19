package ipz.onlinelibrary.notification;

import ipz.onlinelibrary.dto.BookDto;

public record BookCreatedEvent(BookDto book) {
}
