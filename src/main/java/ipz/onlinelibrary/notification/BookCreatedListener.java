package ipz.onlinelibrary.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(BookCreatedListener.class);

    private final BookNotificationService notifications;

    public BookCreatedListener(BookNotificationService notifications) {
        this.notifications = notifications;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void onBookCreated(BookCreatedEvent event) {
        try {
            notifications.announceNewBookAsync(event.book());
        } catch (TaskRejectedException e) {
            log.warn("Async executor saturated; sending announcement for book {} in the caller thread",
                    event.book().id());
            try {
                notifications.announceNewBook(event.book());
            } catch (RuntimeException mailFailure) {
                log.error("Announcement for book {} failed", event.book().id(), mailFailure);
            }
        }
    }
}
