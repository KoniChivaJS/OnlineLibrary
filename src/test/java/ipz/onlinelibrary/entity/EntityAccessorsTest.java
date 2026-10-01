package ipz.onlinelibrary.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EntityAccessorsTest {

    @Test
    void author_constructorAndAccessors() {
        Author author = new Author("Orwell", "bio");
        author.setId(1L);

        assertThat(author.getId()).isEqualTo(1L);
        assertThat(author.getName()).isEqualTo("Orwell");
        assertThat(author.getBio()).isEqualTo("bio");

        author.setName("New");
        author.setBio("new bio");
        assertThat(author.getName()).isEqualTo("New");
        assertThat(author.getBio()).isEqualTo("new bio");
    }

    @Test
    void category_constructorAndAccessors() {
        Category category = new Category("Fiction");
        category.setId(2L);

        assertThat(category.getId()).isEqualTo(2L);
        assertThat(category.getName()).isEqualTo("Fiction");

        category.setName("Sci-Fi");
        assertThat(category.getName()).isEqualTo("Sci-Fi");
    }

    @Test
    void book_accessors() {
        Author author = new Author("Orwell", "bio");
        Category category = new Category("Fiction");
        Book book = new Book();
        book.setId(3L);
        book.setTitle("1984");
        book.setIsbn("123");
        book.setPublicationYear(1949);
        book.setDescription("dystopia");
        book.setAuthor(author);
        book.setCategory(category);

        assertThat(book.getId()).isEqualTo(3L);
        assertThat(book.getTitle()).isEqualTo("1984");
        assertThat(book.getIsbn()).isEqualTo("123");
        assertThat(book.getPublicationYear()).isEqualTo(1949);
        assertThat(book.getDescription()).isEqualTo("dystopia");
        assertThat(book.getAuthor()).isSameAs(author);
        assertThat(book.getCategory()).isSameAs(category);
    }
}
