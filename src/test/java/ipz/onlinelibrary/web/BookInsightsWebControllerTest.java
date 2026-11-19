package ipz.onlinelibrary.web;

import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookInsightsDto;
import ipz.onlinelibrary.exception.ServiceBusyException;
import ipz.onlinelibrary.integration.BookOffer;
import ipz.onlinelibrary.integration.BookRating;
import ipz.onlinelibrary.service.BookInsightsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Renders the real {@code books/insights.html} template with Thymeleaf through
 * MockMvc (service mocked), so the page is verified without DB or Keycloak.
 */
class BookInsightsWebControllerTest {

    private final BookDto book = new BookDto(1L, "1984", "9780451524935", 1949, null, 1L, "George Orwell", null, null);

    private BookInsightsService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        ThymeleafViewResolver viewResolver = new ThymeleafViewResolver();
        viewResolver.setTemplateEngine(engine);
        viewResolver.setCharacterEncoding("UTF-8");

        service = mock(BookInsightsService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new BookInsightsWebController(service))
                .setControllerAdvice(new WebExceptionHandler(mock(GlobalModelAttributes.class)))
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void fullInsights_showRatingOfferAndElapsedTime() throws Exception {
        when(service.getInsights(1L)).thenReturn(new BookInsightsDto(book,
                new BookRating(4.2, 731), new BookOffer(new BigDecimal("455.00"), true), List.of(), 1004));

        mockMvc.perform(get("/books/1/insights"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("1984")))
                .andExpect(content().string(containsString("4.2 / 5 (731 ratings)")))
                .andExpect(content().string(containsString("455.00 UAH · in stock")))
                .andExpect(content().string(containsString("1004 ms")))
                .andExpect(content().string(not(containsString("Unavailable"))));
    }

    @Test
    void partialInsights_showUnavailableReason() throws Exception {
        when(service.getInsights(1L)).thenReturn(new BookInsightsDto(book,
                null, new BookOffer(new BigDecimal("455.00"), false),
                List.of("rating: book has no ISBN, the rating catalog cannot be queried"), 12));

        mockMvc.perform(get("/books/1/insights"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Unavailable")))
                .andExpect(content().string(containsString("rating: book has no ISBN")))
                .andExpect(content().string(containsString("out of stock")));
    }

    @Test
    void executorFull_shows503PageWithTryLater() throws Exception {
        when(service.getInsights(1L)).thenThrow(new ServiceBusyException("Try again in a few seconds.", null));

        mockMvc.perform(get("/books/1/insights"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("503 Service Unavailable")))
                .andExpect(content().string(containsString("Try again in a few seconds.")));
    }
}
