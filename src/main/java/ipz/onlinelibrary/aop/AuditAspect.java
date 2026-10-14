package ipz.onlinelibrary.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;

@Aspect
@Component
@Order(0)
public class AuditAspect {

    private final AuditTrail auditTrail;

    public AuditAspect(AuditTrail auditTrail) {
        this.auditTrail = auditTrail;
    }

    @AfterReturning(pointcut = "@annotation(audited)", returning = "result")
    public void audit(JoinPoint joinPoint, Audited audited, Object result) {
        String details = joinPoint.getSignature().toShortString()
                + " args=" + Arrays.toString(joinPoint.getArgs())
                + (result != null ? " result=" + result : "");
        auditTrail.record(new AuditEntry(Instant.now(), CurrentUser.name(), audited.action(), details));
    }
}
