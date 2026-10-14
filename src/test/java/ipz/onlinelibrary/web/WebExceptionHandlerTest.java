package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.exception.RateLimitExceededException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WebExceptionHandlerTest {

    @Test
    void handleValidation_rendersErrorViewWith400AndSpecificMessage() {
        GlobalModelAttributes globals = mock(GlobalModelAttributes.class);
        when(globals.currentUser()).thenReturn("admin");
        when(globals.isAdmin()).thenReturn(true);
        WebExceptionHandler handler = new WebExceptionHandler(globals);

        ConstraintViolationException ex;
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            ex = new ConstraintViolationException(factory.getValidator()
                    .validate(new BookRequest("title", null, 1000, null, 1L, null)));
        }
        Model model = new ConcurrentModel();

        String view = handler.handleValidation(ex, model);

        assertThat(view).isEqualTo("error");
        assertThat(model.getAttribute("status")).isEqualTo(400);
        assertThat(model.getAttribute("error")).isEqualTo("Bad Request");
        assertThat((String) model.getAttribute("message"))
                .contains("publicationYear 1000 must be between 1450");
        assertThat(model.getAttribute("currentUser")).isEqualTo("admin");
        assertThat(model.getAttribute("isAdmin")).isEqualTo(true);
    }

    @Test
    void handleRateLimit_rendersErrorViewWith429() {
        WebExceptionHandler handler = new WebExceptionHandler(mock(GlobalModelAttributes.class));
        Model model = new ConcurrentModel();

        String view = handler.handleRateLimit(new RateLimitExceededException("Try again in 30 s."), model);

        assertThat(view).isEqualTo("error");
        assertThat(model.getAttribute("status")).isEqualTo(429);
        assertThat(model.getAttribute("error")).isEqualTo("Too Many Requests");
        assertThat(model.getAttribute("message")).isEqualTo("Try again in 30 s.");
    }
}
