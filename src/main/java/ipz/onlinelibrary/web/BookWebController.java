package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.service.AuthorService;
import ipz.onlinelibrary.service.BookService;
import ipz.onlinelibrary.service.CategoryService;
import ipz.onlinelibrary.web.form.BookForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BookWebController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;

    public BookWebController(BookService bookService,
                             AuthorService authorService,
                             CategoryService categoryService) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
    }

    @GetMapping("/books")
    public String list(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "books/list";
    }

    @GetMapping("/books/new")
    public String createForm(Model model) {
        model.addAttribute("book", new BookForm());
        populateReferenceData(model);
        return "books/form";
    }

    @PostMapping("/books")
    public String create(@Valid @ModelAttribute("book") BookForm book,
                         BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            populateReferenceData(model);
            return "books/form";
        }
        bookService.create(toRequest(book));
        return "redirect:/books";
    }

    @GetMapping("/books/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", BookForm.from(bookService.findById(id)));
        populateReferenceData(model);
        return "books/form";
    }

    @PostMapping("/books/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("book") BookForm book,
                         BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            populateReferenceData(model);
            return "books/form";
        }
        bookService.update(id, toRequest(book));
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String delete(@PathVariable Long id) {
        bookService.delete(id);
        return "redirect:/books";
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("authors", authorService.findAll());
        model.addAttribute("categories", categoryService.findAll());
    }

    private BookRequest toRequest(BookForm form) {
        return new BookRequest(form.getTitle(), form.getIsbn(), form.getPublicationYear(),
                form.getDescription(), form.getAuthorId(), form.getCategoryId());
    }
}
