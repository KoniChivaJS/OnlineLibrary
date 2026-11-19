package ipz.onlinelibrary.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void handleNotFound_returns404WithMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Book", 5L);
        WebRequest request = mock(WebRequest.class);

        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Map<String, Object> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("status")).isEqualTo(404);
        assertThat(body.get("error")).isEqualTo(HttpStatus.NOT_FOUND.getReasonPhrase());
        assertThat(body.get("message")).isEqualTo("Book with id 5 not found");
        assertThat(body.get("timestamp")).isNotNull();
    }

    @Test
    void handleValidation_returns400WithJoinedFieldErrors() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "book");
        bindingResult.rejectValue(null, "code", "Title is required");
        bindingResult.addError(new org.springframework.validation.FieldError(
                "book", "title", "Title is required"));
        bindingResult.addError(new org.springframework.validation.FieldError(
                "book", "authorId", "Author is required"));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Map<String, Object> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("status")).isEqualTo(400);
        assertThat((String) body.get("message"))
                .contains("title: Title is required")
                .contains("authorId: Author is required");
    }

    @Test
    void resourceNotFoundException_messageConstructor() {
        ResourceNotFoundException ex = new ResourceNotFoundException("custom message");

        assertThat(ex.getMessage()).isEqualTo("custom message");
    }

    @Test
    void handleRateLimit_returns429WithMessage() {
        RateLimitExceededException ex = new RateLimitExceededException("Rate limit exceeded for BookService.create(..)");

        ResponseEntity<Map<String, Object>> response = handler.handleRateLimit(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).containsEntry("status", 429)
                .containsEntry("message", "Rate limit exceeded for BookService.create(..)");
    }

    @Test
    void handleBusy_returns503WithTryLaterMessage() {
        ServiceBusyException ex = new ServiceBusyException("Try again in a few seconds.", null);

        ResponseEntity<Map<String, Object>> response = handler.handleBusy(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).containsEntry("status", 503)
                .containsEntry("message", "Try again in a few seconds.");
    }
}
