package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.dto.BookInsightsDto;
import ipz.onlinelibrary.service.BookInsightsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookInsightsControllerTest {

    @Test
    void insights_delegatesToService() {
        BookInsightsService service = mock(BookInsightsService.class);
        BookInsightsDto dto = new BookInsightsDto(null, null, null, List.of(), 0);
        when(service.getInsights(1L)).thenReturn(dto);

        assertThat(new BookInsightsController(service).insights(1L)).isSameAs(dto);
    }
}
