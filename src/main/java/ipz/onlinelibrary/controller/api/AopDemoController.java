package ipz.onlinelibrary.controller.api;

import ipz.onlinelibrary.aop.AuditTrail;
import ipz.onlinelibrary.aop.SelfInvocationDemo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/aop-demo")
public class AopDemoController {

    private final SelfInvocationDemo demo;
    private final AuditTrail auditTrail;

    public AopDemoController(SelfInvocationDemo demo, AuditTrail auditTrail) {
        this.demo = demo;
        this.auditTrail = auditTrail;
    }

    /** Calls the method from another bean, through the proxy: audited. */
    @GetMapping("/proxied")
    public Map<String, Object> proxied(@RequestParam(defaultValue = "hello") String note) {
        long before = auditTrail.totalRecorded();
        String result = demo.ping(note);
        return response("proxy", result, before);
    }

    /** Calls the method via this.ping() inside the bean: NOT audited, no error. */
    @GetMapping("/self")
    public Map<String, Object> self(@RequestParam(defaultValue = "hello") String note) {
        long before = auditTrail.totalRecorded();
        String result = demo.pingViaThis(note);
        return response("this.ping()", result, before);
    }

    private Map<String, Object> response(String path, String result, long recordedBefore) {
        return Map.of(
                "callPath", path,
                "result", result,
                "audited", auditTrail.totalRecorded() > recordedBefore);
    }
}
