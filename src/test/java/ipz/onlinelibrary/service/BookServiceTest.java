package ipz.onlinelibrary.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link BookService}. Besides the happy/failure paths, these
 * tests use {@link ArgumentCaptor} to assert that the author and category
 * resolved from the request are actually set on the entity that is persisted
 * (AC7 — verifying side effects, not just "no exception").
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BookMapper mapper;

    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private BookService service;

    // ---------- findAll ----------

    @Test
    void findAll_whenBooksExist_returnsMappedDtos() {
        List<Book> books = List.of(new Book());
        List<BookDto> dtos = List.of(sampleDto());
        when(bookRepository.findAll()).thenReturn(books);
        when(mapper.toDtoList(books)).thenReturn(dtos);

        List<BookDto> result = service.findAll();

        assertThat(result).isEqualTo(dtos);
        verify(bookRepository).findAll();
    }

    // ---------- findById ----------

    @Test
    void findById_whenBookExists_returnsDto() {
        Book book = new Book();
        BookDto dto = sampleDto();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toDto(book)).thenReturn(dto);

        BookDto result = service.findById(1L);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findById_whenBookMissing_throwsNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Book")
                .hasMessageContaining("99");
    }

    // ---------- create ----------

    @Test
    void create_whenAuthorAndCategoryExist_setsBothAndSaves() {
        // Arrange
        BookRequest request = new BookRequest("1984", "isbn", 1949, "desc", 1L, 2L);
        Book newBook = new Book();
        Author author = new Author("Orwell", "bio");
        Category category = new Category("Fiction");
        Book saved = new Book();
        BookDto dto = sampleDto();
        when(mapper.toEntity(request)).thenReturn(newBook);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(bookRepository.save(any(Book.class))).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);

        // Act
        BookDto result = service.create(request);

        // Assert
        assertThat(result).isEqualTo(dto);
        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getAuthor()).isSameAs(author);
        assertThat(captor.getValue().getCategory()).isSameAs(category);
        verify(events).publishEvent(new BookCreatedEvent(dto)); // triggers the async announcement
    }

    @Test
    void create_whenCategoryIdIsNull_savesBookWithoutCategory() {
        // Arrange — boundary: optional category omitted
        BookRequest request = new BookRequest("1984", "isbn", 1949, "desc", 1L, null);
        Book newBook = new Book();
        Author author = new Author("Orwell", "bio");
        when(mapper.toEntity(request)).thenReturn(newBook);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(newBook);
        when(mapper.toDto(newBook)).thenReturn(sampleDto());

        // Act
        service.create(request);

        // Assert — the category repository must not be queried at all
        verifyNoInteractions(categoryRepository);
        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getCategory()).isNull();
        assertThat(captor.getValue().getAuthor()).isSameAs(author);
    }

    @Test
    void create_whenAuthorMissing_throwsNotFoundAndDoesNotSave() {
        BookRequest request = new BookRequest("1984", "isbn", 1949, "desc", 99L, 2L);
        when(mapper.toEntity(request)).thenReturn(new Book());
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Author");
        verify(bookRepository, never()).save(any());
        verifyNoInteractions(events); // nothing created, nothing announced
    }

    @Test
    void create_whenCategoryMissing_throwsNotFoundAndDoesNotSave() {
        BookRequest request = new BookRequest("1984", "isbn", 1949, "desc", 1L, 99L);
        when(mapper.toEntity(request)).thenReturn(new Book());
        when(authorRepository.findById(1L)).thenReturn(Optional.of(new Author("Orwell", "bio")));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category");
        verify(bookRepository, never()).save(any());
    }

    // ---------- update ----------

    @Test
    void update_whenBookExists_appliesChangesResolvesRefsAndSaves() {
        BookRequest request = new BookRequest("New title", "isbn", 2000, "d", 1L, 2L);
        Book existing = new Book();
        Author author = new Author("Orwell", "bio");
        Category category = new Category("Fiction");
        BookDto dto = sampleDto();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(bookRepository.save(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(dto);

        BookDto result = service.update(1L, request);

        assertThat(result).isEqualTo(dto);
        verify(mapper).update(request, existing);
        verify(bookRepository).save(existing);
        assertThat(existing.getAuthor()).isSameAs(author);
        assertThat(existing.getCategory()).isSameAs(category);
    }

    @Test
    void update_whenBookMissing_throwsNotFoundAndDoesNotSave() {
        BookRequest request = new BookRequest("x", null, null, null, 1L, null);
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(bookRepository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void delete_whenBookExists_deletesById() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void delete_whenBookMissing_throwsNotFoundAndDoesNotDelete() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(bookRepository, never()).deleteById(any());
    }

    private BookDto sampleDto() {
        return new BookDto(1L, "1984", "isbn", 1949, "desc", 1L, "Orwell", 2L, "Fiction");
    }
}
