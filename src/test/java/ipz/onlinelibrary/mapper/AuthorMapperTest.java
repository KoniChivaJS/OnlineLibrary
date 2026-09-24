package ipz.onlinelibrary.mapper;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.entity.Author;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorMapperTest {

    private final AuthorMapper mapper = new AuthorMapperImpl();

    @Test
    void toDto_copiesAllFields() {
        // Arrange
        Author author = new Author("Orwell", "bio");
        author.setId(5L);

        // Act
        AuthorDto dto = mapper.toDto(author);

        // Assert
        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.name()).isEqualTo("Orwell");
        assertThat(dto.bio()).isEqualTo("bio");
    }

    @Test
    void toDto_whenNull_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDtoList_mapsEachElement() {
        // Act
        List<AuthorDto> dtos = mapper.toDtoList(List.of(new Author("Orwell", "bio")));

        // Assert
        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).name()).isEqualTo("Orwell");
    }

    @Test
    void toDtoList_whenNull_returnsNull() {
        assertThat(mapper.toDtoList(null)).isNull();
    }

    @Test
    void toEntity_ignoresId() {
        // Arrange
        AuthorRequest request = new AuthorRequest("Orwell", "bio");

        // Act
        Author author = mapper.toEntity(request);

        // Assert
        assertThat(author.getId()).isNull();
        assertThat(author.getName()).isEqualTo("Orwell");
        assertThat(author.getBio()).isEqualTo("bio");
    }

    @Test
    void toEntity_whenNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void update_mutatesTargetKeepingId() {
        // Arrange
        Author author = new Author("Old", "old bio");
        author.setId(9L);
        AuthorRequest request = new AuthorRequest("New", "new bio");

        // Act
        mapper.update(request, author);

        // Assert
        assertThat(author.getId()).isEqualTo(9L);
        assertThat(author.getName()).isEqualTo("New");
        assertThat(author.getBio()).isEqualTo("new bio");
    }

    @Test
    void update_whenRequestNull_leavesTargetUnchanged() {
        // Arrange
        Author author = new Author("Old", "old bio");

        // Act
        mapper.update(null, author);

        // Assert
        assertThat(author.getName()).isEqualTo("Old");
    }
}
