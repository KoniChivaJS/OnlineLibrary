package ipz.onlinelibrary.mapper;

import ipz.onlinelibrary.dto.CategoryDto;
import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.entity.Category;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryMapperTest {

    private final CategoryMapper mapper = new CategoryMapperImpl();

    @Test
    void toDto_copiesAllFields() {
        // Arrange
        Category category = new Category("Fiction");
        category.setId(2L);

        // Act
        CategoryDto dto = mapper.toDto(category);

        // Assert
        assertThat(dto.id()).isEqualTo(2L);
        assertThat(dto.name()).isEqualTo("Fiction");
    }

    @Test
    void toDto_whenNull_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDtoList_mapsEachElement() {
        // Act
        List<CategoryDto> dtos = mapper.toDtoList(List.of(new Category("Fiction")));

        // Assert
        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).name()).isEqualTo("Fiction");
    }

    @Test
    void toDtoList_whenNull_returnsNull() {
        assertThat(mapper.toDtoList(null)).isNull();
    }

    @Test
    void toEntity_ignoresId() {
        // Arrange
        CategoryRequest request = new CategoryRequest("Fiction");

        // Act
        Category category = mapper.toEntity(request);

        // Assert
        assertThat(category.getId()).isNull();
        assertThat(category.getName()).isEqualTo("Fiction");
    }

    @Test
    void toEntity_whenNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void update_mutatesTargetKeepingId() {
        // Arrange
        Category category = new Category("Old");
        category.setId(4L);
        CategoryRequest request = new CategoryRequest("New");

        // Act
        mapper.update(request, category);

        // Assert
        assertThat(category.getId()).isEqualTo(4L);
        assertThat(category.getName()).isEqualTo("New");
    }

    @Test
    void update_whenRequestNull_leavesTargetUnchanged() {
        // Arrange
        Category category = new Category("Old");

        // Act
        mapper.update(null, category);

        // Assert
        assertThat(category.getName()).isEqualTo("Old");
    }
}
