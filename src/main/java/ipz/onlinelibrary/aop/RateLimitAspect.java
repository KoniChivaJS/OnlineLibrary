package ipz.onlinelibrary.aop;

import ipz.onlinelibrary.exception.RateLimitExceededException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

@Aspect
@Component
public class RateLimitAspect {

    private final LongSupplier currentMillis;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitAspect() {
        this(System::currentTimeMillis);
    }

    RateLimitAspect(LongSupplier currentMillis) {
        this.currentMillis = currentMillis;
    }

    @Around("@annotation(rateLimited)")
    public Object enforce(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        String key = CurrentUser.name() + "|" + method;
        long now = currentMillis.getAsLong();
        long windowMillis = rateLimited.windowSeconds() * 1000;

        Window window = windows.compute(key, (k, current) ->
                current == null || now - current.start() >= windowMillis
                        ? new Window(now, 1)
                        : new Window(current.start(), current.count() + 1));

        if (window.count() > rateLimited.maxCalls()) {
            long retryAfterSeconds = Math.max(1, (window.start() + windowMillis - now + 999) / 1000);
            throw new RateLimitExceededException("Rate limit exceeded for " + method + ": max "
                    + rateLimited.maxCalls() + " calls per " + rateLimited.windowSeconds()
                    + " s. Try again in " + retryAfterSeconds + " s.");
        }
        return joinPoint.proceed();
    }

    private record Window(long start, int count) {
    }
}
