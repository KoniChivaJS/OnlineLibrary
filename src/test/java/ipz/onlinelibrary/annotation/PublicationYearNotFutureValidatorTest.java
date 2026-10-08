package ipz.onlinelibrary.annotation;

import ipz.onlinelibrary.dto.BookRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PublicationYearNotFutureValidatorTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void validYear_producesNoViolation() { // AC2
        BookRequest request = new BookRequest("1984", "123", 1949, "d", 7L, 3L);

        Set<ConstraintViolation<BookRequest>> violations = validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void nullYear_isAllowed() { // AC2 (year optional)
        BookRequest request = new BookRequest("1984", "123", null, "d", 7L, 3L);

        assertThat(validate(request)).isEmpty();
    }

    @Test
    void futureYear_producesViolationWithSpecificMessage() { // AC3
        int future = Year.now().getValue() + 5;
        BookRequest request = new BookRequest("1984", "123", future, "d", 7L, 3L);

        Set<ConstraintViolation<BookRequest>> violations = validate(request);

        assertThat(violations).hasSize(1);
        ConstraintViolation<BookRequest> violation = violations.iterator().next();
        assertThat(violation.getMessage())
                .contains(String.valueOf(future))
                .contains("must be between");
        assertThat(violation.getPropertyPath().toString()).isEqualTo("publicationYear");
    }

    @Test
    void tooOldYear_producesViolation() { // AC3
        BookRequest request = new BookRequest("1984", "123", 1200, "d", 7L, 3L);

        Set<ConstraintViolation<BookRequest>> violations = validate(request);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("1200");
    }

    /** Keep only violations raised by our class-level constraint. */
    private Set<ConstraintViolation<BookRequest>> validate(BookRequest request) {
        return validator.validate(request);
    }
}
