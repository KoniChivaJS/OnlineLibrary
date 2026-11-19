package ipz.onlinelibrary.service;

import ipz.onlinelibrary.aop.Audited;
import ipz.onlinelibrary.aop.RateLimited;
import ipz.onlinelibrary.aop.SlowOperationWarning;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.entity.Author;
import ipz.onlinelibrary.entity.Book;
import ipz.onlinelibrary.entity.Category;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.BookMapper;
import ipz.onlinelibrary.notification.BookCreatedEvent;
import ipz.onlinelibrary.repository.AuthorRepository;
import ipz.onlinelibrary.repository.BookRepository;
import ipz.onlinelibrary.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Transactional
@Validated
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookMapper mapper;
    private final ApplicationEventPublisher events;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       CategoryRepository categoryRepository,
                       BookMapper mapper,
                       ApplicationEventPublisher events) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
        this.events = events;
    }

    @SlowOperationWarning(thresholdMs = 200)
    @RateLimited(maxCalls = 5, windowSeconds = 60)
    @Audited(action = "BOOKS_FETCHED")
    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return mapper.toDtoList(bookRepository.findAll());
    }

    @SlowOperationWarning(thresholdMs = 200)
    @Transactional(readOnly = true)
    public BookDto findById(Long id) {
        return mapper.toDto(getEntity(id));
    }

    @Audited(action = "BOOK_CREATE")
    @RateLimited(maxCalls = 5, windowSeconds = 60)
    @PreAuthorize("hasRole('ADMIN')")
    public BookDto create(@Valid BookRequest request) {
        Book book = mapper.toEntity(request);
        book.setAuthor(resolveAuthor(request.authorId()));
        book.setCategory(resolveCategory(request.categoryId()));
        BookDto created = mapper.toDto(bookRepository.save(book));
        // Subscribers' email is sent asynchronously after commit (BookCreatedListener)
        events.publishEvent(new BookCreatedEvent(created));
        return created;
    }

    @Audited(action = "BOOK_UPDATE")
    @PreAuthorize("hasRole('ADMIN')")
    public BookDto update(Long id, @Valid BookRequest request) {
        Book book = getEntity(id);
        mapper.update(request, book);
        book.setAuthor(resolveAuthor(request.authorId()));
        book.setCategory(resolveCategory(request.categoryId()));
        return mapper.toDto(bookRepository.save(book));
    }

    @Audited(action = "BOOK_DELETE")
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book", id);
        }
        bookRepository.deleteById(id);
    }

    private Book getEntity(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    private Author resolveAuthor(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author", authorId));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));
    }
}
