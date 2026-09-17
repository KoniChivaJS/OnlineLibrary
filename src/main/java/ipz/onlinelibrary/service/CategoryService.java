package ipz.onlinelibrary.service;

import ipz.onlinelibrary.dto.CategoryDto;
import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.entity.Category;
import ipz.onlinelibrary.exception.ResourceNotFoundException;
import ipz.onlinelibrary.mapper.CategoryMapper;
import ipz.onlinelibrary.repository.CategoryRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    public CategoryService(CategoryRepository repository, CategoryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id) {
        return mapper.toDto(getEntity(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CategoryDto create(CategoryRequest request) {
        Category category = mapper.toEntity(request);
        return mapper.toDto(repository.save(category));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = getEntity(id);
        mapper.update(request, category);
        return mapper.toDto(repository.save(category));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
        repository.deleteById(id);
    }

    private Category getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
