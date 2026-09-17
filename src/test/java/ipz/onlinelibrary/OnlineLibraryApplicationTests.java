package ipz.onlinelibrary;

import ipz.onlinelibrary.security.KeycloakRoles;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lightweight unit tests that do not boot the Spring context, so they run
 * offline without Keycloak or PostgreSQL. Full end-to-end verification is done
 * through the HTTP request collection in {@code /requests}.
 */
class OnlineLibraryApplicationTests {

    @Test
    void extractsRealmRolesAsSpringAuthorities() {
        Map<String, Object> claims = Map.of(
                "realm_access", Map.of("roles", List.of("ADMIN", "USER", "offline_access")));

        Set<String> authorities = KeycloakRoles.extractAuthorities(claims).stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(authorities).contains("ROLE_ADMIN", "ROLE_USER", "ROLE_OFFLINE_ACCESS");
    }

    @Test
    void returnsNoAuthoritiesWhenClaimMissing() {
        assertThat(KeycloakRoles.extractAuthorities(Map.of())).isEmpty();
        assertThat(KeycloakRoles.extractAuthorities(null)).isEmpty();
    }
}
