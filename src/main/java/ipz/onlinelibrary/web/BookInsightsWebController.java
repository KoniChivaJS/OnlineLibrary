package ipz.onlinelibrary.web;

import ipz.onlinelibrary.service.BookInsightsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** UI page for {@link BookInsightsService}: rating + offer fetched in parallel. */
@Controller
public class BookInsightsWebController {

    private final BookInsightsService insightsService;

    public BookInsightsWebController(BookInsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @GetMapping("/books/{id}/insights")
    public String insights(@PathVariable Long id, Model model) {
        model.addAttribute("insights", insightsService.getInsights(id));
        return "books/insights";
    }
}
