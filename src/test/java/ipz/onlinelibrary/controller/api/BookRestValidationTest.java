package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.exception.ApiExceptionHandler;
import ipz.onlinelibrary.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Real-request check that {@code @PublicationYearNotFuture} on
 * {@code BookRequest} blocks invalid years at the REST boundary with a 400 and a
 * specific message.
 */
class BookRestValidationTest {

    private BookService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(BookService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new BookRestController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void create_withYear1000_returns400AndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"title","publicationYear":1000,"authorId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message",
                        containsString("publicationYear 1000 must be between 1450")));

        verify(service, never()).create(any());
    }
}
