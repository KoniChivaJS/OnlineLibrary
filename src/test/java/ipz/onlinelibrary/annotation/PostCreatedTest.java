package ipz.onlinelibrary.annotation;

import ipz.onlinelibrary.controller.api.BookRestController;
import ipz.onlinelibrary.dto.BookDto;
import ipz.onlinelibrary.dto.BookRequest;
import ipz.onlinelibrary.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PostCreatedTest {

    private BookService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(BookService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new BookRestController(service)).build();
    }

    @Test
    void metaAnnotation_mergesPostMappingAndCreatedStatus() throws Exception { // AC4
        Method create = BookRestController.class.getMethod("create", BookRequest.class);

        RequestMapping requestMapping = AnnotatedElementUtils.findMergedAnnotation(create, RequestMapping.class);
        ResponseStatus responseStatus = AnnotatedElementUtils.findMergedAnnotation(create, ResponseStatus.class);

        assertThat(requestMapping).isNotNull();
        assertThat(requestMapping.method()).containsExactly(RequestMethod.POST);
        assertThat(responseStatus).isNotNull();
        assertThat(responseStatus.value()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void endpoint_routesAndReturns201() throws Exception { // AC5
        BookDto dto = new BookDto(1L, "1984", "123", 1949, "d", 7L, "Orwell", 3L, "Fiction");
        when(service.create(any(BookRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"1984","isbn":"123","publicationYear":1949,
                                 "description":"d","authorId":7,"categoryId":3}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("1984"));
    }
}
