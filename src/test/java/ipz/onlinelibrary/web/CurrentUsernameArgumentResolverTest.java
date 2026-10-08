package ipz.onlinelibrary.web;

import ipz.onlinelibrary.annotation.CurrentUsername;
import ipz.onlinelibrary.controller.api.MeController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for the {@link CurrentUsername} argument resolver (Type 3).
 */
class CurrentUsernameArgumentResolverTest {

    private final CurrentUsernameArgumentResolver resolver = new CurrentUsernameArgumentResolver();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    // ---- fixture methods for MethodParameter ----
    @SuppressWarnings("unused")
    void annotated(@CurrentUsername String username) {
    }

    @SuppressWarnings("unused")
    void plain(String username) {
    }

    private MethodParameter param(String methodName) throws NoSuchMethodException {
        Method method = CurrentUsernameArgumentResolverTest.class
                .getDeclaredMethod(methodName, String.class);
        return new MethodParameter(method, 0);
    }

    @Test
    void supportsParameter_trueForAnnotated_falseForPlain() throws Exception { // AC6
        assertThat(resolver.supportsParameter(param("annotated"))).isTrue();
        assertThat(resolver.supportsParameter(param("plain"))).isFalse();
    }

    @Test
    void resolveArgument_returnsPlainAuthName() throws Exception { // AC7
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "jdoe", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        Object value = resolver.resolveArgument(param("annotated"), null, null, null);

        assertThat(value).isEqualTo("jdoe");
    }

    @Test
    void resolveArgument_returnsOidcPreferredUsername() throws Exception { // AC7
        OidcUser principal = mock(OidcUser.class);
        when(principal.getPreferredUsername()).thenReturn("oidc-user");
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal, "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        Object value = resolver.resolveArgument(param("annotated"), null, null, null);

        assertThat(value).isEqualTo("oidc-user");
    }

    @Test
    void resolveArgument_returnsNullWhenUnauthenticated() throws Exception {
        SecurityContextHolder.clearContext();

        Object value = resolver.resolveArgument(param("annotated"), null, null, null);

        assertThat(value).isNull();
    }

    @Test
    void endpoint_usesResolvedValueInBody() throws Exception { // AC8
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new MeController())
                .setCustomArgumentResolvers(resolver)
                .build();
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "jdoe", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jdoe"));
    }
}
