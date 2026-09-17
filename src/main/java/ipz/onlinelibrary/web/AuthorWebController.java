package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.AuthorRequest;
import ipz.onlinelibrary.service.AuthorService;
import ipz.onlinelibrary.web.form.AuthorForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthorWebController {

    private final AuthorService authorService;

    public AuthorWebController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping("/authors")
    public String list(Model model) {
        model.addAttribute("authors", authorService.findAll());
        return "authors/list";
    }

    @GetMapping("/authors/new")
    public String createForm(Model model) {
        model.addAttribute("author", new AuthorForm());
        return "authors/form";
    }

    @PostMapping("/authors")
    public String create(@Valid @ModelAttribute("author") AuthorForm author, BindingResult binding) {
        if (binding.hasErrors()) {
            return "authors/form";
        }
        authorService.create(new AuthorRequest(author.getName(), author.getBio()));
        return "redirect:/authors";
    }

    @GetMapping("/authors/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("author", AuthorForm.from(authorService.findById(id)));
        return "authors/form";
    }

    @PostMapping("/authors/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("author") AuthorForm author, BindingResult binding) {
        if (binding.hasErrors()) {
            return "authors/form";
        }
        authorService.update(id, new AuthorRequest(author.getName(), author.getBio()));
        return "redirect:/authors";
    }

    @PostMapping("/authors/{id}/delete")
    public String delete(@PathVariable Long id) {
        authorService.delete(id);
        return "redirect:/authors";
    }
}
