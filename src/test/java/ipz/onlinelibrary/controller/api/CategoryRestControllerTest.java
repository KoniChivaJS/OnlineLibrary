package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.dto.CategoryDto;
import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryRestControllerTest {

    @Mock
    private CategoryService service;

    @InjectMocks
    private CategoryRestController controller;

    @Test
    void list_delegatesToService() {
        List<CategoryDto> dtos = List.of(new CategoryDto(1L, "Fiction"));
        when(service.findAll()).thenReturn(dtos);

        assertThat(controller.list()).isEqualTo(dtos);
    }

    @Test
    void get_delegatesToService() {
        CategoryDto dto = new CategoryDto(1L, "Fiction");
        when(service.findById(1L)).thenReturn(dto);

        assertThat(controller.get(1L)).isEqualTo(dto);
    }

    @Test
    void create_delegatesToService() {
        CategoryRequest request = new CategoryRequest("Fiction");
        CategoryDto dto = new CategoryDto(1L, "Fiction");
        when(service.create(request)).thenReturn(dto);

        assertThat(controller.create(request)).isEqualTo(dto);
        verify(service).create(request);
    }

    @Test
    void update_delegatesToService() {
        CategoryRequest request = new CategoryRequest("Fiction");
        CategoryDto dto = new CategoryDto(1L, "Fiction");
        when(service.update(1L, request)).thenReturn(dto);

        assertThat(controller.update(1L, request)).isEqualTo(dto);
    }

    @Test
    void delete_returnsNoContentAndDelegates() {
        ResponseEntity<Void> response = controller.delete(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(1L);
    }
}
