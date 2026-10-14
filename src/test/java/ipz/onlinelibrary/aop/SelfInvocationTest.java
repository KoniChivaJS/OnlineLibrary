package ipz.onlinelibrary.aop;

import ipz.onlinelibrary.controller.api.AopDemoController;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Demonstrates the self-invocation limitation of proxy-based Spring AOP with
 * the real {@link AuditAspect}. Minimal Spring context (aspect + demo beans
 * only), not {@code @SpringBootTest}.
 *
 * <p>Same {@code @Audited} method, two call paths: through the proxy it is
 * audited; through {@code this.ping()} it runs normally but the advice is
 * silently skipped. The missing audit entry is the expected outcome.
 */
@SpringJUnitConfig(SelfInvocationTest.Config.class)
class SelfInvocationTest {

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true) // same proxy mode Spring Boot uses
    @Import({AuditAspect.class, AuditTrail.class, SelfInvocationDemo.class,
            DemoCaller.class, AopDemoController.class})
    static class Config {
    }

    /** A separate bean calling the demo: the "external caller" path. */
    public static class DemoCaller {
        private final SelfInvocationDemo demo;

        public DemoCaller(SelfInvocationDemo demo) {
            this.demo = demo;
        }

        String callPing(String note) {
            return demo.ping(note);
        }
    }

    @Autowired
    private SelfInvocationDemo demo;

    @Autowired
    private DemoCaller caller;

    @Autowired
    private AuditTrail auditTrail;

    @Autowired
    private AopDemoController controller;

    @Test
    void injectedDemoBean_isAProxy() {
        assertThat(AopUtils.isAopProxy(demo)).isTrue();
    }

    @Test
    void callFromTest_goesThroughProxy_isAudited() {
        long before = auditTrail.totalRecorded();

        String result = demo.ping("from-test");

        assertThat(result).isEqualTo("pong:from-test");
        assertThat(auditTrail.totalRecorded()).isEqualTo(before + 1);
        AuditEntry entry = auditTrail.recent().get(0);
        assertThat(entry.action()).isEqualTo("DEMO_PING");
        assertThat(entry.details()).contains("ping").contains("from-test");
    }

    @Test
    void callFromAnotherBean_isAudited() {
        long before = auditTrail.totalRecorded();

        caller.callPing("from-bean");

        assertThat(auditTrail.totalRecorded()).isEqualTo(before + 1);
    }

    @Test
    void selfInvocationViaThis_runsMethod_butAdviceSilentlySkipped() {
        long before = auditTrail.totalRecorded();

        String result = demo.pingViaThis("self");

        assertThat(result).isEqualTo("pong:self");                   // method body ran, no error
        assertThat(auditTrail.totalRecorded()).isEqualTo(before);    // ...but nothing was audited
    }

    @Test
    void httpDemoEndpoints_reportWhichPathWasAudited() {
        assertThat(controller.proxied("x"))
                .containsEntry("audited", true)
                .containsEntry("result", "pong:x");
        assertThat(controller.self("x"))
                .containsEntry("audited", false)
                .containsEntry("result", "pong:x");
    }
}
