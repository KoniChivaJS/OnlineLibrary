package ipz.onlinelibrary.notification;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.integration.MailClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class BookNotificationService {

    static final String SUBSCRIBERS = "subscribers@online-library.local";

    private final MailClient mailClient;

    public BookNotificationService(MailClient mailClient) {
        this.mailClient = mailClient;
    }

    @Async
    public void announceNewBookAsync(BookDto book) {
        announceNewBook(book);
    }

    public void announceNewBook(BookDto book) {
        mailClient.send(SUBSCRIBERS,
                "New in the library: " + book.title(),
                book.title() + " by " + book.authorName() + " is now available.");
    }
}
