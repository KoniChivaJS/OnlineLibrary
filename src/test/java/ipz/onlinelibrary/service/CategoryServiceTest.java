package ipz.onlinelibrary.service;

import ipz.onlinelibrary.dto.CategoryDto;
import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.entity.Category;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.CategoryMapper;
import ipz.onlinelibrary.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CategoryService} — mocked dependencies, no Spring context.
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @Mock
    private CategoryMapper mapper;

    @InjectMocks
    private CategoryService service;

    @Test
    void findAll_whenCategoriesExist_returnsMappedDtos() {
        List<Category> categories = List.of(new Category("Fiction"));
        List<CategoryDto> dtos = List.of(new CategoryDto(1L, "Fiction"));
        when(repository.findAll()).thenReturn(categories);
        when(mapper.toDtoList(categories)).thenReturn(dtos);

        List<CategoryDto> result = service.findAll();

        assertThat(result).isEqualTo(dtos);
        verify(repository).findAll();
    }

    @Test
    void findById_whenCategoryExists_returnsDto() {
        Category category = new Category("Fiction");
        CategoryDto dto = new CategoryDto(1L, "Fiction");
        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(mapper.toDto(category)).thenReturn(dto);

        CategoryDto result = service.findById(1L);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findById_whenCategoryMissing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category")
                .hasMessageContaining("99");
    }

    @Test
    void create_whenValidRequest_savesAndReturnsDto() {
        CategoryRequest request = new CategoryRequest("Fiction");
        Category entity = new Category("Fiction");
        Category saved = new Category("Fiction");
        CategoryDto dto = new CategoryDto(1L, "Fiction");
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);

        CategoryDto result = service.create(request);

        assertThat(result).isEqualTo(dto);
        verify(repository).save(entity);
    }

    @Test
    void update_whenCategoryExists_updatesAndReturnsDto() {
        CategoryRequest request = new CategoryRequest("Renamed");
        Category existing = new Category("Old");
        CategoryDto dto = new CategoryDto(1L, "Renamed");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(dto);

        CategoryDto result = service.update(1L, request);

        assertThat(result).isEqualTo(dto);
        verify(mapper).update(request, existing);
        verify(repository).save(existing);
    }

    @Test
    void update_whenCategoryMissing_throwsNotFoundAndDoesNotSave() {
        CategoryRequest request = new CategoryRequest("x");
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_whenCategoryExists_deletesById() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_whenCategoryMissing_throwsNotFoundAndDoesNotDelete() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }
}
