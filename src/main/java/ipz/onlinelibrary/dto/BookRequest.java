package ipz.onlinelibrary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255)
        String title,

        @Size(max = 20)
        String isbn,

        Integer publicationYear,

        @Size(max = 4000)
        String description,

        @NotNull(message = "Author is required")
        Long authorId,

        Long categoryId
) {
}
