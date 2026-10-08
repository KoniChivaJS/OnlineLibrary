package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.annotation.CurrentUsername;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/me")
public class MeController {

    @GetMapping
    public Map<String, String> me(@CurrentUsername String username) {
        return Map.of("username", username == null ? "anonymous" : username);
    }
}
