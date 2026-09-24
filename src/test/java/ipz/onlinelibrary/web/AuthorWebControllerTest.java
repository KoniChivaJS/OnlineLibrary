package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.service.AuthorService;
import ipz.onlinelibrary.web.form.AuthorForm;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorWebControllerTest {

    @Mock
    private AuthorService authorService;

    @Mock
    private BindingResult binding;

    @InjectMocks
    private AuthorWebController controller;

    @Test
    void list_addsAuthorsAndReturnsView() {
        Model model = new ConcurrentModel();
        List<AuthorDto> authors = List.of(new AuthorDto(1L, "Orwell", "bio"));
        when(authorService.findAll()).thenReturn(authors);

        String view = controller.list(model);

        assertThat(view).isEqualTo("authors/list");
        assertThat(model.getAttribute("authors")).isEqualTo(authors);
    }

    @Test
    void createForm_addsEmptyForm() {
        Model model = new ConcurrentModel();

        String view = controller.createForm(model);

        assertThat(view).isEqualTo("authors/form");
        assertThat(model.getAttribute("author")).isInstanceOf(AuthorForm.class);
    }

    @Test
    void create_whenValid_savesAndRedirects() {
        AuthorForm form = new AuthorForm();
        form.setName("Orwell");
        when(binding.hasErrors()).thenReturn(false);

        String view = controller.create(form, binding);

        assertThat(view).isEqualTo("redirect:/authors");
        verify(authorService).create(any(AuthorRequest.class));
    }

    @Test
    void create_whenErrors_returnsForm() {
        when(binding.hasErrors()).thenReturn(true);

        String view = controller.create(new AuthorForm(), binding);

        assertThat(view).isEqualTo("authors/form");
        verify(authorService, never()).create(any());
    }

    @Test
    void editForm_populatesFormFromExistingAuthor() {
        Model model = new ConcurrentModel();
        when(authorService.findById(1L)).thenReturn(new AuthorDto(1L, "Orwell", "bio"));

        String view = controller.editForm(1L, model);

        assertThat(view).isEqualTo("authors/form");
        assertThat(model.getAttribute("author")).isInstanceOf(AuthorForm.class);
    }

    @Test
    void update_whenValid_updatesAndRedirects() {
        AuthorForm form = new AuthorForm();
        form.setName("New");
        when(binding.hasErrors()).thenReturn(false);

        String view = controller.update(1L, form, binding);

        assertThat(view).isEqualTo("redirect:/authors");
        verify(authorService).update(eq(1L), any(AuthorRequest.class));
    }

    @Test
    void update_whenErrors_returnsForm() {
        when(binding.hasErrors()).thenReturn(true);

        String view = controller.update(1L, new AuthorForm(), binding);

        assertThat(view).isEqualTo("authors/form");
        verify(authorService, never()).update(any(), any());
    }

    @Test
    void delete_deletesAndRedirects() {
        String view = controller.delete(1L);

        assertThat(view).isEqualTo("redirect:/authors");
        verify(authorService).delete(1L);
    }
}
