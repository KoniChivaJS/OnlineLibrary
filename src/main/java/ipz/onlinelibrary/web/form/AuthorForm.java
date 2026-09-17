package ipz.onlinelibrary.web.form;

import ipz.onlinelibrary.dto.AuthorDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthorForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 4000)
    private String bio;

    public AuthorForm() {
    }

    public static AuthorForm from(AuthorDto dto) {
        AuthorForm form = new AuthorForm();
        form.id = dto.id();
        form.name = dto.name();
        form.bio = dto.bio();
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

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
