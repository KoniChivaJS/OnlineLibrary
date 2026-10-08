package ipz.onlinelibrary.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.stream.Collectors;

/**
 * Turns service-level validation failures raised from the Thymeleaf UI into a
 * 400 error page that names the broken rule, instead of a bare 500. Scoped to
 * the UI controllers' package so the REST API keeps its JSON handler.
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

        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        model.addAttribute("message", message);
        // @ModelAttribute methods do not run for exception handlers; add the
        // nav attributes explicitly so the header still shows the logged-in user.
        model.addAttribute("currentUser", globalModelAttributes.currentUser());
        model.addAttribute("isAdmin", globalModelAttributes.isAdmin());
        return "error";
    }
}
