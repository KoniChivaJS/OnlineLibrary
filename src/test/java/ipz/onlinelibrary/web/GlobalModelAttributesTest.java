package ipz.onlinelibrary.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalModelAttributesTest {

    private final GlobalModelAttributes advice = new GlobalModelAttributes();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void currentUser_whenNoAuthentication_returnsNull() {
        SecurityContextHolder.clearContext();

        assertThat(advice.currentUser()).isNull();
    }

    @Test
    void currentUser_whenAnonymous_returnsNull() {
        AnonymousAuthenticationToken anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser",
                List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        SecurityContextHolder.getContext().setAuthentication(anon);

        assertThat(advice.currentUser()).isNull();
    }

    @Test
    void currentUser_whenOidcWithPreferredUsername_returnsPreferred() {
        OidcUser principal = mock(OidcUser.class);
        when(principal.getPreferredUsername()).thenReturn("jdoe");
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal, "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThat(advice.currentUser()).isEqualTo("jdoe");
    }

    @Test
    void currentUser_whenOidcWithoutPreferredUsername_fallsBackToName() {
        OidcUser principal = mock(OidcUser.class);
        when(principal.getPreferredUsername()).thenReturn(null);
        when(principal.getName()).thenReturn("the-subject");
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal, "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThat(advice.currentUser()).isEqualTo("the-subject");
    }

    @Test
    void currentUser_whenPlainPrincipal_returnsAuthName() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "plainUser", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThat(advice.currentUser()).isEqualTo("plainUser");
    }

    @Test
    void isAdmin_whenNoAuthentication_returnsFalse() {
        SecurityContextHolder.clearContext();

        assertThat(advice.isAdmin()).isFalse();
    }

    @Test
    void isAdmin_whenAdminRolePresent_returnsTrue() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThat(advice.isAdmin()).isTrue();
    }

    @Test
    void isAdmin_whenOnlyUserRole_returnsFalse() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "user", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThat(advice.isAdmin()).isFalse();
    }
}
