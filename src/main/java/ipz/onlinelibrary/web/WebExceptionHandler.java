package ipz.onlinelibrary.web;

import ipz.onlinelibrary.exception.RateLimitExceededException;
import ipz.onlinelibrary.exception.ServiceBusyException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.stream.Collectors;

/**
 * Turns service-level failures raised from the Thymeleaf UI (validation: 400,
 * rate limit: 429) into an error page that names the reason, instead of a bare
 * 500. Scoped to the UI controllers' package so the REST API keeps its JSON
 * handler.
 */
@ControllerAdvice(basePackages = "ipz.onlinelibrary.web")
public class WebExceptionHandler {

    private final GlobalModelAttributes globalModelAttributes;

    public WebExceptionHandler(GlobalModelAttributes globalModelAttributes) {
        this.globalModelAttributes = globalModelAttributes;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidation(ConstraintViolationException ex, Model model) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .collect(Collectors.joining("; "));

        return errorView(model, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(RateLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public String handleRateLimit(RateLimitExceededException ex, Model model) {
        return errorView(model, HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
    }

    @ExceptionHandler(ServiceBusyException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleBusy(ServiceBusyException ex, Model model) {
        return errorView(model, HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    private String errorView(Model model, HttpStatus status, String message) {
        model.addAttribute("status", status.value());
        model.addAttribute("error", status.getReasonPhrase());
        model.addAttribute("message", message);
        // @ModelAttribute methods do not run for exception handlers; add the
        // nav attributes explicitly so the header still shows the logged-in user.
        model.addAttribute("currentUser", globalModelAttributes.currentUser());
        model.addAttribute("isAdmin", globalModelAttributes.isAdmin());
        return "error";
    }
}
