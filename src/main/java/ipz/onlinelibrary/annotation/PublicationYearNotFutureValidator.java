package ipz.onlinelibrary.annotation;

import ipz.onlinelibrary.dto.BookRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

public class PublicationYearNotFutureValidator
        implements ConstraintValidator<PublicationYearNotFuture, BookRequest> {

    static final int MIN_YEAR = 1450;

    @Override
    public boolean isValid(BookRequest request, ConstraintValidatorContext context) {
        if (request == null || request.publicationYear() == null) {
            return true;
        }
        int year = request.publicationYear();
        int currentYear = Year.now().getValue();
        if (year >= MIN_YEAR && year <= currentYear) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("publicationYear " + year + " must be between " + MIN_YEAR + " and " + currentYear)
                .addPropertyNode("publicationYear")
                .addConstraintViolation();
        return false;
    }
}
