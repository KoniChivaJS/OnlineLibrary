package ipz.onlinelibrary.dto;

public record BookDto(
        Long id,
        String title,
        String isbn,
        Integer publicationYear,
        String description,
        Long authorId,
        String authorName,
        Long categoryId,
        String categoryName
) {
}
