package ipz.onlinelibrary.web.form;

import ipz.onlinelibrary.dto.BookDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookForm {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 20)
    private String isbn;

    private Integer publicationYear;

    @Size(max = 4000)
    private String description;

    @NotNull(message = "Author is required")
    private Long authorId;

    private Long categoryId;

    public BookForm() {
    }

    public static BookForm from(BookDto dto) {
        BookForm form = new BookForm();
        form.id = dto.id();
        form.title = dto.title();
        form.isbn = dto.isbn();
        form.publicationYear = dto.publicationYear();
        form.description = dto.description();
        form.authorId = dto.authorId();
        form.categoryId = dto.categoryId();
        return form;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
