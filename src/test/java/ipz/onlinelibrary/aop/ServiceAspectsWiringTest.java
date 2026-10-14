package ipz.onlinelibrary.aop;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.entity.Author;
import ipz.onlinelibrary.entity.Book;
import ipz.onlinelibrary.exception.RateLimitExceededException;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.BookMapper;
import ipz.onlinelibrary.repository.AuthorRepository;
import ipz.onlinelibrary.repository.BookRepository;
import ipz.onlinelibrary.repository.CategoryRepository;
import ipz.onlinelibrary.service.BookService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Proves the annotations placed on the real {@link BookService} are picked up
 * by the aspects' {@code @annotation(...)} pointcuts when the service is called
 * from outside through its proxy. Minimal Spring context: the three aspects,
 * {@link BookService} and mocked repositories — no database, no Boot.
 */
@SpringJUnitConfig(ServiceAspectsWiringTest.Config.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // fresh rate-limit windows
class ServiceAspectsWiringTest {

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    @Import({AuditAspect.class, AuditTrail.class, RateLimitAspect.class,
            SlowOperationAspect.class, BookService.class})
    static class Config {
        @Bean
        BookRepository bookRepository() {
            return mock(BookRepository.class);
        }

        @Bean
        AuthorRepository authorRepository() {
            return mock(AuthorRepository.class);
        }

        @Bean
        CategoryRepository categoryRepository() {
            return mock(CategoryRepository.class);
        }

        @Bean
        BookMapper bookMapper() {
            return mock(BookMapper.class);
        }
    }

    @Autowired
    private BookService bookService;

    @Autowired
    private AuditTrail auditTrail;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookMapper mapper;

    @BeforeEach
    void loginAsAdmin() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    // ---------- @Audited ----------

    @Test
    void delete_existingBook_writesAuditEntry() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.delete(1L);

        AuditEntry entry = auditTrail.recent().get(0);
        assertThat(entry.action()).isEqualTo("BOOK_DELETE");
        assertThat(entry.user()).isEqualTo("admin");
        assertThat(entry.details()).contains("BookService.delete").contains("[1]");
    }

    @Test
    void delete_missingBook_throws_andIsNotAudited() {
        when(bookRepository.existsById(99L)).thenReturn(false);
        long before = auditTrail.totalRecorded();

        assertThatThrownBy(() -> bookService.delete(99L)).isInstanceOf(ResourceNotFoundException.class);

        assertThat(auditTrail.totalRecorded()).isEqualTo(before); // @AfterReturning: failures not audited
    }

    // ---------- @RateLimited(maxCalls = 5) ----------

    @Test
    void create_sixthCallInWindow_isRejected_beforeTouchingRepository() {
        stubSuccessfulCreate();
        BookRequest request = new BookRequest("t", null, 2000, null, 1L, null);

        for (int i = 0; i < 5; i++) {
            bookService.create(request);
        }

        assertThatThrownBy(() -> bookService.create(request))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("max 5 calls per 60 s");
        verify(bookRepository, times(5)).save(any());
        assertThat(auditTrail.recent()).filteredOn(e -> e.action().equals("BOOK_CREATE")).hasSize(5);
    }

    // ---------- @SlowOperationWarning ----------

    @Test
    void findAll_isTimedByAspect() {
        Logger logger = (Logger) LoggerFactory.getLogger(SlowOperationAspect.class);
        Level originalLevel = logger.getLevel();
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        logger.setLevel(Level.DEBUG);
        try {
            bookService.findAll();
        } finally {
            logger.detachAppender(appender);
            logger.setLevel(originalLevel);
        }

        assertThat(appender.list).singleElement()
                .satisfies(e -> assertThat(e.getFormattedMessage())
                        .startsWith("BookService.findAll() took")
                        .endsWith("(threshold 200 ms)"));
    }

    private void stubSuccessfulCreate() {
        when(mapper.toEntity(any())).thenAnswer(inv -> new Book());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(new Author("a", "b")));
        when(bookRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDto(any())).thenReturn(
                new BookDto(1L, "t", null, 2000, null, 1L, "a", null, null));
    }
}
