package ipz.onlinelibrary.aop;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test of {@link SlowOperationAspect}. A fake clock advances by a chosen
 * amount while the mocked join point "runs"; log output is captured with a
 * Logback list appender. No Spring context.
 */
class SlowOperationAspectTest {

    private final AtomicLong nanos = new AtomicLong();
    private final SlowOperationAspect aspect = new SlowOperationAspect(nanos::get);
    private final SlowOperationWarning budget200ms = budget(200);

    private ProceedingJoinPoint joinPoint;
    private Logger logger;
    private Level originalLevel;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(signature.toShortString()).thenReturn("BookService.findAll()");
        when(joinPoint.getSignature()).thenReturn(signature);

        logger = (Logger) LoggerFactory.getLogger(SlowOperationAspect.class);
        originalLevel = logger.getLevel();
        logger.setLevel(Level.DEBUG);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        logger.setLevel(originalLevel);
    }

    @Test
    void slowCall_logsWarnAndReturnsResult() throws Throwable {
        when(joinPoint.proceed()).thenAnswer(inv -> {
            nanos.addAndGet(350_000_000L); // 350 ms
            return "books";
        });

        Object result = aspect.measure(joinPoint, budget200ms);

        assertThat(result).isEqualTo("books");
        verify(joinPoint, times(1)).proceed();
        assertThat(appender.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.WARN);
            assertThat(event.getFormattedMessage())
                    .isEqualTo("SLOW BookService.findAll() took 350 ms (threshold 200 ms)");
        });
    }

    @Test
    void fastCall_onlyDebug_noWarn() throws Throwable {
        when(joinPoint.proceed()).thenAnswer(inv -> {
            nanos.addAndGet(20_000_000L); // 20 ms
            return "books";
        });

        aspect.measure(joinPoint, budget200ms);

        assertThat(appender.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.DEBUG);
            assertThat(event.getFormattedMessage()).contains("took 20 ms");
        });
    }

    @Test
    void callExactlyAtThreshold_isNotSlow() throws Throwable {
        when(joinPoint.proceed()).thenAnswer(inv -> {
            nanos.addAndGet(200_000_000L);
            return null;
        });

        aspect.measure(joinPoint, budget200ms);

        assertThat(appender.list).noneMatch(e -> e.getLevel() == Level.WARN);
    }

    @Test
    void failingSlowCall_stillMeasuredAndExceptionPropagates() throws Throwable {
        IllegalStateException failure = new IllegalStateException("db down");
        when(joinPoint.proceed()).thenAnswer(inv -> {
            nanos.addAndGet(500_000_000L);
            throw failure;
        });

        assertThatThrownBy(() -> aspect.measure(joinPoint, budget200ms)).isSameAs(failure);
        assertThat(appender.list).singleElement()
                .satisfies(e -> assertThat(e.getLevel()).isEqualTo(Level.WARN));
    }

    private static SlowOperationWarning budget(long thresholdMs) {
        return new SlowOperationWarning() {
            @Override
            public long thresholdMs() {
                return thresholdMs;
            }

            @Override
            public Class<SlowOperationWarning> annotationType() {
                return SlowOperationWarning.class;
            }
        };
    }
}
