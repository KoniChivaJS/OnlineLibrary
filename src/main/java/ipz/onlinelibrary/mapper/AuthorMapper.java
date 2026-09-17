package ipz.onlinelibrary.mapper;

import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper
public interface AuthorMapper {

    AuthorDto toDto(Author author);

    List<AuthorDto> toDtoList(List<Author> authors);

    @Mapping(target = "id", ignore = true)
    Author toEntity(AuthorRequest request);

    @Mapping(target = "id", ignore = true)
    void update(AuthorRequest request, @MappingTarget Author author);
}
