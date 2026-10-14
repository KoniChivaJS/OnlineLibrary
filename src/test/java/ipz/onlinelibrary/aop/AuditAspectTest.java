package ipz.onlinelibrary.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test of {@link AuditAspect}: mocked join point and audit trail, no
 * Spring context.
 */
class AuditAspectTest {

    private AuditTrail auditTrail;
    private AuditAspect aspect;
    private JoinPoint joinPoint;

    @BeforeEach
    void setUp() {
        auditTrail = mock(AuditTrail.class);
        aspect = new AuditAspect(auditTrail);
        joinPoint = mock(JoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.toShortString()).thenReturn("BookService.delete(..)");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{5L});
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordsActionUserAndCallDetails() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

        aspect.audit(joinPoint, audited("BOOK_DELETE"), null);

        AuditEntry entry = captureEntry();
        assertThat(entry.action()).isEqualTo("BOOK_DELETE");
        assertThat(entry.user()).isEqualTo("admin");
        assertThat(entry.details()).isEqualTo("BookService.delete(..) args=[5]");
        assertThat(entry.timestamp()).isNotNull();
    }

    @Test
    void includesReturnedValueWhenPresent() {
        aspect.audit(joinPoint, audited("BOOK_CREATE"), "BookDto[id=9]");

        assertThat(captureEntry().details()).endsWith(" result=BookDto[id=9]");
    }

    @Test
    void unauthenticatedCaller_isRecordedAsAnonymous() {
        SecurityContextHolder.clearContext();

        aspect.audit(joinPoint, audited("BOOK_DELETE"), null);

        assertThat(captureEntry().user()).isEqualTo("anonymous");
    }

    private AuditEntry captureEntry() {
        ArgumentCaptor<AuditEntry> captor = ArgumentCaptor.forClass(AuditEntry.class);
        verify(auditTrail).record(captor.capture());
        return captor.getValue();
    }

    private static Audited audited(String action) {
        return new Audited() {
            @Override
            public String action() {
                return action;
            }

            @Override
            public Class<Audited> annotationType() {
                return Audited.class;
            }
        };
    }
}
