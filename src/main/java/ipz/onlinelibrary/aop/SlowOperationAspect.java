package ipz.onlinelibrary.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.function.LongSupplier;

@Aspect
@Component
public class SlowOperationAspect {

    private static final Logger log = LoggerFactory.getLogger(SlowOperationAspect.class);

    private final LongSupplier nanoTime;

    public SlowOperationAspect() {
        this(System::nanoTime);
    }

    SlowOperationAspect(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    @Around("@annotation(warning)")
    public Object measure(ProceedingJoinPoint joinPoint, SlowOperationWarning warning) throws Throwable {
        long start = nanoTime.getAsLong();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMs = (nanoTime.getAsLong() - start) / 1_000_000;
            String method = joinPoint.getSignature().toShortString();
            if (elapsedMs > warning.thresholdMs()) {
                log.warn("SLOW {} took {} ms (threshold {} ms)", method, elapsedMs, warning.thresholdMs());
            } else {
                log.debug("{} took {} ms (threshold {} ms)", method, elapsedMs, warning.thresholdMs());
            }
        }
    }
}
