package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.service.AuthorService;
import ipz.onlinelibrary.service.BookService;
import ipz.onlinelibrary.service.CategoryService;
import ipz.onlinelibrary.web.form.BookForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookWebControllerTest {

    @Mock
    private BookService bookService;

    @Mock
    private AuthorService authorService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private BindingResult binding;

    @InjectMocks
    private BookWebController controller;

    private BookDto sampleDto() {
        return new BookDto(1L, "1984", "123", 1949, "d", 7L, "Orwell", 3L, "Fiction");
    }

    @Test
    void list_addsBooksAndReturnsView() {
        // Arrange
        Model model = new ConcurrentModel();
        when(bookService.findAll()).thenReturn(List.of(sampleDto()));

        // Act
        String view = controller.list(model);

        // Assert
        assertThat(view).isEqualTo("books/list");
        assertThat(model.getAttribute("books")).isEqualTo(List.of(sampleDto()));
    }

    @Test
    void createForm_addsEmptyFormAndReferenceData() {
        // Arrange
        Model model = new ConcurrentModel();

        // Act
        String view = controller.createForm(model);

        // Assert
        assertThat(view).isEqualTo("books/form");
        assertThat(model.getAttribute("book")).isInstanceOf(BookForm.class);
        assertThat(model.containsAttribute("authors")).isTrue();
        assertThat(model.containsAttribute("categories")).isTrue();
    }

    @Test
    void create_whenValid_savesAndRedirects() {
        // Arrange
        Model model = new ConcurrentModel();
        when(binding.hasErrors()).thenReturn(false);
        BookForm form = new BookForm();
        form.setTitle("1984");
        form.setAuthorId(7L);

        // Act
        String view = controller.create(form, binding, model);

        // Assert
        assertThat(view).isEqualTo("redirect:/books");
        verify(bookService).create(any(BookRequest.class));
    }

    @Test
    void create_whenErrors_returnsFormWithoutSaving() {
        // Arrange
        Model model = new ConcurrentModel();
        when(binding.hasErrors()).thenReturn(true);

        // Act
        String view = controller.create(new BookForm(), binding, model);

        // Assert
        assertThat(view).isEqualTo("books/form");
        assertThat(model.containsAttribute("authors")).isTrue();
        verify(bookService, never()).create(any());
    }

    @Test
    void editForm_populatesFormFromExistingBook() {
        // Arrange
        Model model = new ConcurrentModel();
        when(bookService.findById(1L)).thenReturn(sampleDto());

        // Act
        String view = controller.editForm(1L, model);

        // Assert
        assertThat(view).isEqualTo("books/form");
        assertThat(model.getAttribute("book")).isInstanceOf(BookForm.class);
        assertThat(model.containsAttribute("categories")).isTrue();
    }

    @Test
    void update_whenValid_updatesAndRedirects() {
        // Arrange
        Model model = new ConcurrentModel();
        when(binding.hasErrors()).thenReturn(false);
        BookForm form = new BookForm();
        form.setTitle("New");
        form.setAuthorId(7L);

        // Act
        String view = controller.update(1L, form, binding, model);

        // Assert
        assertThat(view).isEqualTo("redirect:/books");
        verify(bookService).update(org.mockito.ArgumentMatchers.eq(1L), any(BookRequest.class));
    }

    @Test
    void update_whenErrors_returnsForm() {
        // Arrange
        Model model = new ConcurrentModel();
        when(binding.hasErrors()).thenReturn(true);

        // Act
        String view = controller.update(1L, new BookForm(), binding, model);

        // Assert
        assertThat(view).isEqualTo("books/form");
        verify(bookService, never()).update(any(), any());
    }

    @Test
    void delete_deletesAndRedirects() {
        // Act
        String view = controller.delete(1L);

        // Assert
        assertThat(view).isEqualTo("redirect:/books");
        verify(bookService).delete(1L);
    }
}
