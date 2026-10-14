package ipz.onlinelibrary.service;

import ipz.onlinelibrary.aop.Audited;
import ipz.onlinelibrary.aop.SlowOperationWarning;
import ipz.onlinelibrary.dto.AuthorDto;
import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.entity.Author;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.AuthorMapper;
import ipz.onlinelibrary.repository.AuthorRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository repository;
    private final AuthorMapper mapper;

    public AuthorService(AuthorRepository repository, AuthorMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @SlowOperationWarning(thresholdMs = 200)
    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) {
        return mapper.toDto(getEntity(id));
    }

    @Audited(action = "AUTHOR_CREATE")
    @PreAuthorize("hasRole('ADMIN')")
    public AuthorDto create(AuthorRequest request) {
        Author author = mapper.toEntity(request);
        return mapper.toDto(repository.save(author));
    }

    @Audited(action = "AUTHOR_UPDATE")
    @PreAuthorize("hasRole('ADMIN')")
    public AuthorDto update(Long id, AuthorRequest request) {
        Author author = getEntity(id);
        mapper.update(request, author);
        return mapper.toDto(repository.save(author));
    }

    @Audited(action = "AUTHOR_DELETE")
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Author", id);
        }
        repository.deleteById(id);
    }

    private Author getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }
}
