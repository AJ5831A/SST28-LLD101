import java.util.*;

/**
 * Demo06 — Ex6: Notification Demo (LSP)
 * Compile & run: javac Demo06.java && java Demo06
 */
public class Demo06 {
    public static void main(String[] args) {
        System.out.println("=== Notification Demo ===");
        AuditLog audit = new AuditLog();

        Notification n = new Notification("Welcome", "Hello and welcome to SST!", "riya@sst.edu", "9876543210");

        NotificationSender email = new EmailSender(audit);
        NotificationSender sms = new SmsSender(audit);
        NotificationSender wa = new WhatsAppSender(audit);

        email.send(n);
        sms.send(n);
        SendResult waResult = wa.send(n);
        if (!waResult.success) {
            System.out.println("WA ERROR: " + waResult.error);
        }

        System.out.println("AUDIT entries=" + audit.size());
    }
}

// --- Data ---
class Notification {
    final String subject;
    final String body;
    final String email;
    final String phone;

    Notification(String subject, String body, String email, String phone) {
        this.subject = subject;
        this.body = body;
        this.email = email;
        this.phone = phone;
    }
}

class SendResult {
    final boolean success;
    final String error;

    private SendResult(boolean success, String error) {
        this.success = success;
        this.error = error;
    }

    static SendResult ok() {
        return new SendResult(true, null);
    }

    static SendResult fail(String error) {
        return new SendResult(false, error);
    }
}

// --- Audit ---
class AuditLog {
    private final List<String> entries = new ArrayList<>();

    void add(String e) {
        entries.add(e);
    }

    int size() {
        return entries.size();
    }
}

// --- Base class ---
abstract class NotificationSender {
    protected final AuditLog audit;

    protected NotificationSender(AuditLog audit) {
        this.audit = audit;
    }

    abstract SendResult send(Notification n);
}

// --- Implementations ---
class EmailSender extends NotificationSender {
    EmailSender(AuditLog audit) {
        super(audit);
    }

    @Override
    SendResult send(Notification n) {
        System.out.println("EMAIL -> to=" + n.email + " subject=" + n.subject + " body=" + n.body);
        audit.add("email sent");
        return SendResult.ok();
    }
}

class SmsSender extends NotificationSender {
    SmsSender(AuditLog audit) {
        super(audit);
    }

    @Override
    SendResult send(Notification n) {
        System.out.println("SMS -> to=" + n.phone + " body=" + n.body);
        audit.add("sms sent");
        return SendResult.ok();
    }
}

class WhatsAppSender extends NotificationSender {
    WhatsAppSender(AuditLog audit) {
        super(audit);
    }

    @Override
    SendResult send(Notification n) {
        if (n.phone == null || !n.phone.startsWith("+")) {
            audit.add("WA failed");
            return SendResult.fail("phone must start with + and country code");
        }
        System.out.println("WA -> to=" + n.phone + " body=" + n.body);
        audit.add("wa sent");
        return SendResult.ok();
    }
}
