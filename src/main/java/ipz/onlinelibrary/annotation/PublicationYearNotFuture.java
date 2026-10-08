package ipz.onlinelibrary.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PublicationYearNotFutureValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PublicationYearNotFuture {

    String message() default "publicationYear must be between 1450 and the current year";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
