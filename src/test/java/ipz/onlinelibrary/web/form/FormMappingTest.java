package ipz.onlinelibrary.web.form;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.CategoryDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FormMappingTest {

    @Test
    void bookForm_fromDto_copiesAllFields() {
        BookDto dto = new BookDto(1L, "1984", "123", 1949, "d", 7L, "Orwell", 3L, "Fiction");

        BookForm form = BookForm.from(dto);

        assertThat(form.getId()).isEqualTo(1L);
        assertThat(form.getTitle()).isEqualTo("1984");
        assertThat(form.getIsbn()).isEqualTo("123");
        assertThat(form.getPublicationYear()).isEqualTo(1949);
        assertThat(form.getDescription()).isEqualTo("d");
        assertThat(form.getAuthorId()).isEqualTo(7L);
        assertThat(form.getCategoryId()).isEqualTo(3L);
    }

    @Test
    void bookForm_settersRoundTrip() {
        BookForm form = new BookForm();
        form.setId(2L);
        form.setTitle("t");
        form.setIsbn("i");
        form.setPublicationYear(2000);
        form.setDescription("desc");
        form.setAuthorId(5L);
        form.setCategoryId(6L);

        assertThat(form.getId()).isEqualTo(2L);
        assertThat(form.getTitle()).isEqualTo("t");
        assertThat(form.getIsbn()).isEqualTo("i");
        assertThat(form.getPublicationYear()).isEqualTo(2000);
        assertThat(form.getDescription()).isEqualTo("desc");
        assertThat(form.getAuthorId()).isEqualTo(5L);
        assertThat(form.getCategoryId()).isEqualTo(6L);
    }

    @Test
    void authorForm_fromDto_copiesAllFields() {
        AuthorForm form = AuthorForm.from(new AuthorDto(1L, "Orwell", "bio"));

        assertThat(form.getId()).isEqualTo(1L);
        assertThat(form.getName()).isEqualTo("Orwell");
        assertThat(form.getBio()).isEqualTo("bio");
    }

    @Test
    void authorForm_settersRoundTrip() {
        AuthorForm form = new AuthorForm();
        form.setId(3L);
        form.setName("n");
        form.setBio("b");

        assertThat(form.getId()).isEqualTo(3L);
        assertThat(form.getName()).isEqualTo("n");
        assertThat(form.getBio()).isEqualTo("b");
    }

    @Test
    void categoryForm_fromDto_copiesAllFields() {
        CategoryForm form = CategoryForm.from(new CategoryDto(1L, "Fiction"));

        assertThat(form.getId()).isEqualTo(1L);
        assertThat(form.getName()).isEqualTo("Fiction");
    }

    @Test
    void categoryForm_settersRoundTrip() {
        CategoryForm form = new CategoryForm();
        form.setId(4L);
        form.setName("n");

        assertThat(form.getId()).isEqualTo(4L);
        assertThat(form.getName()).isEqualTo("n");
    }
}
