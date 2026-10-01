package ipz.onlinelibrary.web;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HomeControllerTest {

    private final HomeController controller = new HomeController();

    @Test
    void home_returnsHomeView() {
        assertThat(controller.home()).isEqualTo("home");
    }

    @Test
    void admin_returnsAdminView() {
        assertThat(controller.admin()).isEqualTo("admin");
    }
}
