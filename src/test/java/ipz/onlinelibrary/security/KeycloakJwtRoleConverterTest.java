package ipz.onlinelibrary.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakJwtRoleConverterTest {

    private final KeycloakJwtRoleConverter converter = new KeycloakJwtRoleConverter();

    @Test
    void convert_whenJwtHasRealmRoles_buildsTokenWithPrefixedAuthoritiesAndName() {
        // Arrange
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("preferred_username", "admin")
                .claim("realm_access", Map.of("roles", List.of("ADMIN", "USER")))
                .build();

        // Act
        AbstractAuthenticationToken result = converter.convert(jwt);

        // Assert
        assertThat(result.getName()).isEqualTo("admin");
        Set<String> authorities = result.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertThat(authorities).containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    void convert_whenJwtHasNoRealmRoles_buildsTokenWithoutAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("preferred_username", "user")
                .build();

        AbstractAuthenticationToken result = converter.convert(jwt);

        assertThat(result.getAuthorities()).isEmpty();
        assertThat(result.getName()).isEqualTo("user");
    }
}
