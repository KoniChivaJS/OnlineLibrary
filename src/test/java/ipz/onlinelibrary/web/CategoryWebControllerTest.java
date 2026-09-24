package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.CategoryDto;
import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.service.CategoryService;
import ipz.onlinelibrary.web.form.CategoryForm;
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
class CategoryWebControllerTest {

    @Mock
    private CategoryService categoryService;

    @Mock
    private BindingResult binding;

    @InjectMocks
    private CategoryWebController controller;

    @Test
    void list_addsCategoriesAndReturnsView() {
        Model model = new ConcurrentModel();
        List<CategoryDto> categories = List.of(new CategoryDto(1L, "Fiction"));
        when(categoryService.findAll()).thenReturn(categories);

        String view = controller.list(model);

        assertThat(view).isEqualTo("categories/list");
        assertThat(model.getAttribute("categories")).isEqualTo(categories);
    }

    @Test
    void createForm_addsEmptyForm() {
        Model model = new ConcurrentModel();

        String view = controller.createForm(model);

        assertThat(view).isEqualTo("categories/form");
        assertThat(model.getAttribute("category")).isInstanceOf(CategoryForm.class);
    }

    @Test
    void create_whenValid_savesAndRedirects() {
        CategoryForm form = new CategoryForm();
        form.setName("Fiction");
        when(binding.hasErrors()).thenReturn(false);

        String view = controller.create(form, binding);

        assertThat(view).isEqualTo("redirect:/categories");
        verify(categoryService).create(any(CategoryRequest.class));
    }

    @Test
    void create_whenErrors_returnsForm() {
        when(binding.hasErrors()).thenReturn(true);

        String view = controller.create(new CategoryForm(), binding);

        assertThat(view).isEqualTo("categories/form");
        verify(categoryService, never()).create(any());
    }

    @Test
    void editForm_populatesFormFromExistingCategory() {
        Model model = new ConcurrentModel();
        when(categoryService.findById(1L)).thenReturn(new CategoryDto(1L, "Fiction"));

        String view = controller.editForm(1L, model);

        assertThat(view).isEqualTo("categories/form");
        assertThat(model.getAttribute("category")).isInstanceOf(CategoryForm.class);
    }

    @Test
    void update_whenValid_updatesAndRedirects() {
        CategoryForm form = new CategoryForm();
        form.setName("New");
        when(binding.hasErrors()).thenReturn(false);

        String view = controller.update(1L, form, binding);

        assertThat(view).isEqualTo("redirect:/categories");
        verify(categoryService).update(eq(1L), any(CategoryRequest.class));
    }

    @Test
    void update_whenErrors_returnsForm() {
        when(binding.hasErrors()).thenReturn(true);

        String view = controller.update(1L, new CategoryForm(), binding);

        assertThat(view).isEqualTo("categories/form");
        verify(categoryService, never()).update(any(), any());
    }

    @Test
    void delete_deletesAndRedirects() {
        String view = controller.delete(1L);

        assertThat(view).isEqualTo("redirect:/categories");
        verify(categoryService).delete(1L);
    }
}
