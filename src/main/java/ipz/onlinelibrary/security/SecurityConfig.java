package ipz.onlinelibrary.security;

import java.util.HashSet;
import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @org.springframework.core.annotation.Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Filter-chain level restriction: only ADMIN may delete via the API
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtRoleConverter())));
        return http.build();
    }

    @Bean
    @org.springframework.core.annotation.Order(2)
    public SecurityFilterChain uiFilterChain(HttpSecurity http,
            ClientRegistrationRepository clientRegistrationRepository) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/css/**", "/js/**", "/webjars/**",
                                "/error", "/favicon.ico").permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        // Creating/editing pages and all UI mutations are ADMIN-only
                        .requestMatchers("/books/new", "/books/*/edit",
                                "/authors/new", "/authors/*/edit",
                                "/categories/new", "/categories/*/edit").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/books/**", "/authors/**",
                                "/categories/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2Login(login -> login
                        .userInfoEndpoint(userInfo -> userInfo
                                .userAuthoritiesMapper(oidcAuthoritiesMapper())))
                .logout(logout -> logout
                        // RP-Initiated Logout: also ends the Keycloak SSO session,
                        // not just the local application session.
                        .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository))
                        .permitAll());
        return http.build();
    }

    /**
     * After a local logout, redirects the browser to Keycloak's end-session
     * endpoint (with the id_token_hint) so the Keycloak SSO cookie is cleared
     * too. Without this, clicking "Log in" again silently re-authenticates the
     * same user because Keycloak still has a live session.
     */
    private LogoutSuccessHandler oidcLogoutSuccessHandler(ClientRegistrationRepository repository) {
        OidcClientInitiatedLogoutSuccessHandler handler =
                new OidcClientInitiatedLogoutSuccessHandler(repository);
        handler.setPostLogoutRedirectUri("{baseUrl}"); // back to the app home page
        return handler;
    }

    private GrantedAuthoritiesMapper oidcAuthoritiesMapper() {
        return authorities -> {
            Set<GrantedAuthority> mapped = new HashSet<>();
            authorities.forEach(authority -> {
                mapped.add(authority);
                if (authority instanceof OidcUserAuthority oidcAuthority) {
                    mapped.addAll(KeycloakRoles.extractAuthorities(oidcAuthority.getIdToken().getClaims()));
                    if (oidcAuthority.getUserInfo() != null) {
                        mapped.addAll(KeycloakRoles.extractAuthorities(oidcAuthority.getUserInfo().getClaims()));
                    }
                }
            });
            return mapped;
        };
    }
}
