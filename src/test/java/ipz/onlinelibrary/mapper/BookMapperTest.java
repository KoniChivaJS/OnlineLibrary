package ipz.onlinelibrary.mapper;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.entity.Author;
import ipz.onlinelibrary.entity.Book;
import ipz.onlinelibrary.entity.Category;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookMapperTest {

    private final BookMapper mapper = new BookMapperImpl();

    @Test
    void toDto_flattensAuthorAndCategory() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        author.setId(7L);
        Category category = new Category("Fiction");
        category.setId(3L);
        Book book = new Book();
        book.setId(1L);
        book.setTitle("1984");
        book.setIsbn("123");
        book.setPublicationYear(1949);
        book.setDescription("dystopia");
        book.setAuthor(author);
        book.setCategory(category);

        // Act
        BookDto dto = mapper.toDto(book);

        // Assert
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("1984");
        assertThat(dto.isbn()).isEqualTo("123");
        assertThat(dto.publicationYear()).isEqualTo(1949);
        assertThat(dto.description()).isEqualTo("dystopia");
        assertThat(dto.authorId()).isEqualTo(7L);
        assertThat(dto.authorName()).isEqualTo("Orwell");
        assertThat(dto.categoryId()).isEqualTo(3L);
        assertThat(dto.categoryName()).isEqualTo("Fiction");
    }

    @Test
    void toDto_whenNull_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_whenNoCategory_leavesCategoryFieldsNull() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        author.setId(7L);
        Book book = new Book();
        book.setTitle("1984");
        book.setAuthor(author);

        // Act
        BookDto dto = mapper.toDto(book);

        // Assert
        assertThat(dto.authorId()).isEqualTo(7L);
        assertThat(dto.categoryId()).isNull();
        assertThat(dto.categoryName()).isNull();
    }

    @Test
    void toDtoList_mapsEachElement() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        author.setId(7L);
        Book book = new Book();
        book.setTitle("1984");
        book.setAuthor(author);

        // Act
        List<BookDto> dtos = mapper.toDtoList(List.of(book));

        // Assert
        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).title()).isEqualTo("1984");
    }

    @Test
    void toDtoList_whenNull_returnsNull() {
        assertThat(mapper.toDtoList(null)).isNull();
    }

    @Test
    void toEntity_ignoresRelationsAndId() {
        // Arrange
        BookRequest request = new BookRequest("1984", "123", 1949, "dystopia", 7L, 3L);

        // Act
        Book book = mapper.toEntity(request);

        // Assert
        assertThat(book.getId()).isNull();
        assertThat(book.getTitle()).isEqualTo("1984");
        assertThat(book.getIsbn()).isEqualTo("123");
        assertThat(book.getPublicationYear()).isEqualTo(1949);
        assertThat(book.getDescription()).isEqualTo("dystopia");
        assertThat(book.getAuthor()).isNull();
        assertThat(book.getCategory()).isNull();
    }

    @Test
    void toEntity_whenNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void update_mutatesTargetLeavingRelationsUntouched() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Old");
        book.setAuthor(author);
        BookRequest request = new BookRequest("New", "999", 2000, "desc", 42L, 42L);

        // Act
        mapper.update(request, book);

        // Assert
        assertThat(book.getId()).isEqualTo(1L);
        assertThat(book.getTitle()).isEqualTo("New");
        assertThat(book.getIsbn()).isEqualTo("999");
        assertThat(book.getPublicationYear()).isEqualTo(2000);
        assertThat(book.getAuthor()).isSameAs(author);
    }

    @Test
    void update_whenRequestNull_leavesTargetUnchanged() {
        // Arrange
        Book book = new Book();
        book.setTitle("Old");

        // Act
        mapper.update(null, book);

        // Assert
        assertThat(book.getTitle()).isEqualTo("Old");
    }
}
