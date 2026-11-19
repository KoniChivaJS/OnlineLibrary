package ipz.onlinelibrary.exception;

/** The async executor is full; the client should retry later (HTTP 503). */
public class ServiceBusyException extends RuntimeException {

    public ServiceBusyException(String message, Throwable cause) {
        super(message, cause);
    }
}
