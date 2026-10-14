package ipz.onlinelibrary.aop;

import ipz.onlinelibrary.exception.RateLimitExceededException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test of {@link RateLimitAspect}'s decision logic. The join point is a
 * Mockito mock and time is a controllable counter: no Spring context.
 */
class RateLimitAspectTest {

    private final AtomicLong now = new AtomicLong(1_000_000);
    private final RateLimitAspect aspect = new RateLimitAspect(now::get);
    private final RateLimited limit = limit(2, 60);

    private ProceedingJoinPoint joinPoint;

    @BeforeEach
    void setUp() throws Throwable {
        joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.toShortString()).thenReturn("BookService.create(..)");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenReturn("created");
        loginAs("admin");
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void underLimit_proceedsAndReturnsTargetResult() throws Throwable {
        assertThat(aspect.enforce(joinPoint, limit)).isEqualTo("created");
        assertThat(aspect.enforce(joinPoint, limit)).isEqualTo("created");

        verify(joinPoint, times(2)).proceed();
    }

    @Test
    void overLimit_throwsAndDoesNotProceed() throws Throwable {
        aspect.enforce(joinPoint, limit);
        aspect.enforce(joinPoint, limit);

        assertThatThrownBy(() -> aspect.enforce(joinPoint, limit))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("BookService.create(..)")
                .hasMessageContaining("max 2 calls per 60 s");

        // only the two allowed calls reached the target; the third never ran
        verify(joinPoint, times(2)).proceed();
    }

    @Test
    void zeroAllowedCalls_neverProceeds() throws Throwable {
        assertThatThrownBy(() -> aspect.enforce(joinPoint, limit(0, 60)))
                .isInstanceOf(RateLimitExceededException.class);

        verify(joinPoint, never()).proceed();
    }

    @Test
    void afterWindowExpires_callsAreAllowedAgain() throws Throwable {
        aspect.enforce(joinPoint, limit);
        aspect.enforce(joinPoint, limit);
        assertThatThrownBy(() -> aspect.enforce(joinPoint, limit))
                .isInstanceOf(RateLimitExceededException.class);

        now.addAndGet(60_000); // next window

        assertThat(aspect.enforce(joinPoint, limit)).isEqualTo("created");
        verify(joinPoint, times(3)).proceed();
    }

    @Test
    void limitsAreTrackedPerUser() throws Throwable {
        aspect.enforce(joinPoint, limit);
        aspect.enforce(joinPoint, limit);

        loginAs("another-admin");

        assertThat(aspect.enforce(joinPoint, limit)).isEqualTo("created");
    }

    @Test
    void retryHintCountsDownToWindowEnd() {
        RateLimited oneCall = limit(1, 60);
        assertThatThrownBy(() -> {
            aspect.enforce(joinPoint, oneCall);
            now.addAndGet(45_000);
            aspect.enforce(joinPoint, oneCall);
        }).hasMessageContaining("Try again in 15 s");
    }

    private static void loginAs(String user) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                user, "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    private static RateLimited limit(int maxCalls, long windowSeconds) {
        return new RateLimited() {
            @Override
            public int maxCalls() {
                return maxCalls;
            }

            @Override
            public long windowSeconds() {
                return windowSeconds;
            }

            @Override
            public Class<RateLimited> annotationType() {
                return RateLimited.class;
            }
        };
    }
}
