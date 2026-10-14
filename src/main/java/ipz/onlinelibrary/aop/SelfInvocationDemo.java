package ipz.onlinelibrary.aop;

import org.springframework.stereotype.Component;

@Component
public class SelfInvocationDemo {

    @Audited(action = "DEMO_PING")
    public String ping(String note) {
        return "pong:" + note;
    }

    public String pingViaThis(String note) {
        return this.ping(note);
    }
}
