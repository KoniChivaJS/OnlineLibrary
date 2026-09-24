package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.service.BookService;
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
class BookRestControllerTest {

    @Mock
    private BookService service;

    @InjectMocks
    private BookRestController controller;

    private BookDto sampleDto() {
        return new BookDto(1L, "1984", "123", 1949, "d", 7L, "Orwell", 3L, "Fiction");
    }

    @Test
    void list_delegatesToService() {
        // Arrange
        List<BookDto> dtos = List.of(sampleDto());
        when(service.findAll()).thenReturn(dtos);

        // Act + Assert
        assertThat(controller.list()).isEqualTo(dtos);
    }

    @Test
    void get_delegatesToService() {
        // Arrange
        BookDto dto = sampleDto();
        when(service.findById(1L)).thenReturn(dto);

        // Act + Assert
        assertThat(controller.get(1L)).isEqualTo(dto);
    }

    @Test
    void create_delegatesToService() {
        // Arrange
        BookRequest request = new BookRequest("1984", "123", 1949, "d", 7L, 3L);
        BookDto dto = sampleDto();
        when(service.create(request)).thenReturn(dto);

        // Act + Assert
        assertThat(controller.create(request)).isEqualTo(dto);
        verify(service).create(request);
    }

    @Test
    void update_delegatesToService() {
        // Arrange
        BookRequest request = new BookRequest("1984", "123", 1949, "d", 7L, 3L);
        BookDto dto = sampleDto();
        when(service.update(1L, request)).thenReturn(dto);

        // Act + Assert
        assertThat(controller.update(1L, request)).isEqualTo(dto);
    }

    @Test
    void delete_returnsNoContentAndDelegates() {
        // Act
        ResponseEntity<Void> response = controller.delete(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).delete(1L);
    }
}
