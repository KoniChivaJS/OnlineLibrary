package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.CategoryRequest;
import ipz.onlinelibrary.service.CategoryService;
import ipz.onlinelibrary.web.form.CategoryForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CategoryWebController {

    private final CategoryService categoryService;

    public CategoryWebController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/list";
    }

    @GetMapping("/categories/new")
    public String createForm(Model model) {
        model.addAttribute("category", new CategoryForm());
        return "categories/form";
    }

    @PostMapping("/categories")
    public String create(@Valid @ModelAttribute("category") CategoryForm category, BindingResult binding) {
        if (binding.hasErrors()) {
            return "categories/form";
        }
        categoryService.create(new CategoryRequest(category.getName()));
        return "redirect:/categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", CategoryForm.from(categoryService.findById(id)));
        return "categories/form";
    }

    @PostMapping("/categories/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") CategoryForm category, BindingResult binding) {
        if (binding.hasErrors()) {
            return "categories/form";
        }
        categoryService.update(id, new CategoryRequest(category.getName()));
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/categories";
    }
}
