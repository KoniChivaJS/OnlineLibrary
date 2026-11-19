package ipz.onlinelibrary.notification;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.integration.MailClient;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskRejectedException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class BookCreatedListenerTest {

    private final BookDto book = new BookDto(7L, "Dune", null, 1965, null, 1L, "Herbert", null, null);
    private final BookNotificationService notifications = mock(BookNotificationService.class);
    private final BookCreatedListener listener = new BookCreatedListener(notifications);

    @Test
    void normally_startsFireAndForgetAnnouncement() {
        listener.onBookCreated(new BookCreatedEvent(book));

        verify(notifications).announceNewBookAsync(book);
        verify(notifications, never()).announceNewBook(book);
    }

    @Test
    void executorFull_sendsInCallerThreadInstead() {
        doThrow(new TaskRejectedException("pool full")).when(notifications).announceNewBookAsync(book);

        listener.onBookCreated(new BookCreatedEvent(book));

        verify(notifications).announceNewBook(book);
    }

    @Test
    void executorFull_andMailFails_requestIsNotFailed() {
        doThrow(new TaskRejectedException("pool full")).when(notifications).announceNewBookAsync(book);
        doThrow(new IllegalStateException("SMTP down")).when(notifications).announceNewBook(book);

        assertThatCode(() -> listener.onBookCreated(new BookCreatedEvent(book))).doesNotThrowAnyException();
    }

    @Test
    void announcementEmail_goesToSubscribersWithBookTitle() {
        MailClient mailClient = mock(MailClient.class);

        new BookNotificationService(mailClient).announceNewBook(book);

        verify(mailClient).send(eq(BookNotificationService.SUBSCRIBERS),
                eq("New in the library: Dune"), contains("Dune by Herbert"));
    }
}
