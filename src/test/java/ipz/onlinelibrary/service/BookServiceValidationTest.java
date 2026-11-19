package ipz.onlinelibrary.service;

import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.mapper.BookMapper;
import ipz.onlinelibrary.repository.AuthorRepository;
import ipz.onlinelibrary.repository.BookRepository;
import ipz.onlinelibrary.repository.CategoryRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.beanvalidation.MethodValidationInterceptor;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Proves {@link BookService} rejects invalid requests itself, so callers that
 * skip REST {@code @Valid} (the Thymeleaf UI) cannot persist bad data. The
 * service is wrapped in the same method-validation interceptor Spring applies
 * to {@code @Validated} beans.
 */
class BookServiceValidationTest {

    private ValidatorFactory factory;
    private BookRepository bookRepository;
    private BookService service;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        bookRepository = mock(BookRepository.class);
        BookService target = new BookService(bookRepository, mock(AuthorRepository.class),
                mock(CategoryRepository.class), mock(BookMapper.class),
                mock(ApplicationEventPublisher.class));

        ProxyFactory proxyFactory = new ProxyFactory(target);
        proxyFactory.setProxyTargetClass(true);
        proxyFactory.addAdvice(new MethodValidationInterceptor(factory.getValidator()));
        service = (BookService) proxyFactory.getProxy();
    }

    @AfterEach
    void tearDown() {
        factory.close();
    }

    @Test
    void create_withYearBefore1450_isRejectedAndNotSaved() {
        BookRequest request = new BookRequest("title", null, 1000, null, 1L, null);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("publicationYear 1000 must be between 1450");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void update_withFutureYear_isRejectedAndNotSaved() {
        BookRequest request = new BookRequest("title", null, 3000, null, 1L, null);

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("publicationYear 3000");
        verify(bookRepository, never()).save(any());
    }
}
