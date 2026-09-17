package ipz.onlinelibrary.web.form;

import ipz.onlinelibrary.dto.CategoryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    public CategoryForm() {
    }

    public static CategoryForm from(CategoryDto dto) {
        CategoryForm form = new CategoryForm();
        form.id = dto.id();
        form.name = dto.name();
        return form;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
