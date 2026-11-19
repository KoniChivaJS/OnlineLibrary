package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.dto.BookInsightsDto;
import ipz.onlinelibrary.service.BookInsightsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookInsightsController {

    private final BookInsightsService service;

    public BookInsightsController(BookInsightsService service) {
        this.service = service;
    }

    @GetMapping("/{id}/insights")
    public BookInsightsDto insights(@PathVariable Long id) {
        return service.getInsights(id);
    }
}
