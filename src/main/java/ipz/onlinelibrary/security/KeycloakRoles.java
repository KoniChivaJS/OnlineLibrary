package ipz.onlinelibrary.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class KeycloakRoles {

    public static final String ROLE_PREFIX = "ROLE_";

    private KeycloakRoles() {
    }

    @SuppressWarnings("unchecked")
    public static Collection<GrantedAuthority> extractAuthorities(Map<String, Object> claims) {
        if (claims == null) {
            return List.of();
        }
        Object realmAccess = claims.get("realm_access");
        if (!(realmAccess instanceof Map<?, ?> realmAccessMap)) {
            return List.of();
        }
        Object roles = realmAccessMap.get("roles");
        if (!(roles instanceof Collection<?> roleCollection)) {
            return List.of();
        }
        return roleCollection.stream()
                .map(Object::toString)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(ROLE_PREFIX + role.toUpperCase()))
                .toList();
    }
}
