package ipz.onlinelibrary.service;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.entity.Author;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.AuthorMapper;
import ipz.onlinelibrary.repository.AuthorRepository;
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
 * Unit tests for {@link AuthorService}. Dependencies (repository + mapper) are
 * mocked with Mockito; no Spring context is started (AC3, AC5).
 */
@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository repository;

    @Mock
    private AuthorMapper mapper;

    @InjectMocks
    private AuthorService service;

    // ---------- findAll ----------

    @Test
    void findAll_whenAuthorsExist_returnsMappedDtos() {
        // Arrange
        List<Author> authors = List.of(new Author("Orwell", "bio"));
        List<AuthorDto> dtos = List.of(new AuthorDto(1L, "Orwell", "bio"));
        when(repository.findAll()).thenReturn(authors);
        when(mapper.toDtoList(authors)).thenReturn(dtos);

        // Act
        List<AuthorDto> result = service.findAll();

        // Assert
        assertThat(result).isEqualTo(dtos);
        verify(repository).findAll();
    }

    // ---------- findById ----------

    @Test
    void findById_whenAuthorExists_returnsDto() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        AuthorDto dto = new AuthorDto(1L, "Orwell", "bio");
        when(repository.findById(1L)).thenReturn(Optional.of(author));
        when(mapper.toDto(author)).thenReturn(dto);

        // Act
        AuthorDto result = service.findById(1L);

        // Assert
        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findById_whenAuthorMissing_throwsNotFound() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Author")
                .hasMessageContaining("99");
    }

    // ---------- create ----------

    @Test
    void create_whenValidRequest_savesAndReturnsDto() {
        // Arrange
        AuthorRequest request = new AuthorRequest("Orwell", "bio");
        Author entity = new Author("Orwell", "bio");
        Author saved = new Author("Orwell", "bio");
        AuthorDto dto = new AuthorDto(1L, "Orwell", "bio");
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);

        // Act
        AuthorDto result = service.create(request);

        // Assert
        assertThat(result).isEqualTo(dto);
        verify(repository).save(entity); // AC7: side effect verified
    }

    // ---------- update ----------

    @Test
    void update_whenAuthorExists_updatesAndReturnsDto() {
        // Arrange
        AuthorRequest request = new AuthorRequest("New name", "new bio");
        Author existing = new Author("Old", "old bio");
        AuthorDto dto = new AuthorDto(1L, "New name", "new bio");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        when(mapper.toDto(existing)).thenReturn(dto);

        // Act
        AuthorDto result = service.update(1L, request);

        // Assert
        assertThat(result).isEqualTo(dto);
        verify(mapper).update(request, existing); // AC7: mapping applied to the managed entity
        verify(repository).save(existing);
    }

    @Test
    void update_whenAuthorMissing_throwsNotFoundAndDoesNotSave() {
        // Arrange
        AuthorRequest request = new AuthorRequest("x", null);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void delete_whenAuthorExists_deletesById() {
        // Arrange
        when(repository.existsById(1L)).thenReturn(true);

        // Act
        service.delete(1L);

        // Assert
        verify(repository).deleteById(1L); // AC7
    }

    @Test
    void delete_whenAuthorMissing_throwsNotFoundAndDoesNotDelete() {
        // Arrange
        when(repository.existsById(99L)).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }
}
