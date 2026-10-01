package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.service.AuthorService;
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
class AuthorRestControllerTest {

    @Mock
    private AuthorService service;

    @InjectMocks
    private AuthorRestController controller;

    @Test
    void list_delegatesToService() {
        List<AuthorDto> dtos = List.of(new AuthorDto(1L, "Orwell", "bio"));
        when(service.findAll()).thenReturn(dtos);

        assertThat(controller.list()).isEqualTo(dtos);
    }

    @Test
    void get_delegatesToService() {
        AuthorDto dto = new AuthorDto(1L, "Orwell", "bio");
        when(service.findById(1L)).thenReturn(dto);

        assertThat(controller.get(1L)).isEqualTo(dto);
    }

    @Test
    void create_delegatesToService() {
        AuthorRequest request = new AuthorRequest("Orwell", "bio");
        AuthorDto dto = new AuthorDto(1L, "Orwell", "bio");
        when(service.create(request)).thenReturn(dto);

        assertThat(controller.create(request)).isEqualTo(dto);
        verify(service).create(request);
    }

    @Test
    void update_delegatesToService() {
        AuthorRequest request = new AuthorRequest("Orwell", "bio");
        AuthorDto dto = new AuthorDto(1L, "Orwell", "bio");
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
