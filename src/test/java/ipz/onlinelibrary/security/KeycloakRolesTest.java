package ipz.onlinelibrary.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the pure role-extraction logic used by both authentication
 * mechanisms. No mocks needed — it is a pure function over a claims map.
 */
class KeycloakRolesTest {

    @Test
    void extractAuthorities_withRealmRoles_returnsPrefixedUppercaseAuthorities() {
        Map<String, Object> claims = Map.of(
                "realm_access", Map.of("roles", List.of("ADMIN", "user")));

        Set<String> authorities = names(KeycloakRoles.extractAuthorities(claims));

        assertThat(authorities).containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    void extractAuthorities_whenClaimsNull_returnsEmpty() {
        assertThat(KeycloakRoles.extractAuthorities(null)).isEmpty();
    }

    @Test
    void extractAuthorities_whenRealmAccessMissing_returnsEmpty() {
        assertThat(KeycloakRoles.extractAuthorities(Map.of("sub", "abc"))).isEmpty();
    }

    @Test
    void extractAuthorities_whenRealmAccessNotAMap_returnsEmpty() {
        assertThat(KeycloakRoles.extractAuthorities(Map.of("realm_access", "not-a-map"))).isEmpty();
    }

    @Test
    void extractAuthorities_whenRolesMissing_returnsEmpty() {
        Map<String, Object> claims = Map.of("realm_access", Map.of("something", "else"));
        assertThat(KeycloakRoles.extractAuthorities(claims)).isEmpty();
    }

    private Set<String> names(java.util.Collection<GrantedAuthority> authorities) {
        return authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }
}
