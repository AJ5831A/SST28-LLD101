import java.util.*;

/**
 * Demo03 — Ex3: Placement Eligibility (OCP)
 * Compile & run: javac Demo03.java && java Demo03
 */
public class Demo03 {
    public static void main(String[] args) {
        System.out.println("=== Placement Eligibility ===");
        StudentProfile s = new StudentProfile("23BCS1001", "Ayaan", 8.10, 72, 18, LegacyFlags.NONE);

        List<EligibilityRule> rules = List.of(
                new DisciplinaryRule(),
                new CgrRule(),
                new AttendanceRule(),
                new CreditsRule());

        EligibilityEngine engine = new EligibilityEngine(rules, new FakeEligibilityStore());
        engine.runAndPrint(s);
    }
}

// --- Data ---
class StudentProfile {
    final String rollNo;
    final String name;
    final double cgr;
    final int attendancePct;
    final int earnedCredits;
    final int disciplinaryFlag;

    StudentProfile(String rollNo, String name, double cgr, int attendancePct, int earnedCredits, int disciplinaryFlag) {
        this.rollNo = rollNo;
        this.name = name;
        this.cgr = cgr;
        this.attendancePct = attendancePct;
        this.earnedCredits = earnedCredits;
        this.disciplinaryFlag = disciplinaryFlag;
    }
}

class LegacyFlags {
    static final int NONE = 0;
    static final int WARNING = 1;
    static final int SUSPENDED = 2;

    static String nameOf(int f) {
        return switch (f) {
            case WARNING -> "WARNING";
            case SUSPENDED -> "SUSPENDED";
            default -> "NONE";
        };
    }
}

// --- Rule interface ---
interface EligibilityRule {
    String check(StudentProfile s);
}

// --- Rule implementations ---
class DisciplinaryRule implements EligibilityRule {
    public String check(StudentProfile s) {
        if (s.disciplinaryFlag != LegacyFlags.NONE)
            return "disciplinary flag present";
        return null;
    }
}

class CgrRule implements EligibilityRule {
    public String check(StudentProfile s) {
        if (s.cgr < 8.0)
            return "CGR below 8.0";
        return null;
    }
}

class AttendanceRule implements EligibilityRule {
    public String check(StudentProfile s) {
        if (s.attendancePct < 75)
            return "attendance below 75";
        return null;
    }
}

class CreditsRule implements EligibilityRule {
    public String check(StudentProfile s) {
        if (s.earnedCredits < 20)
            return "credits below 20";
        return null;
    }
}

// --- Store ---
class FakeEligibilityStore {
    void save(String roll, String status) {
        System.out.println("Saved evaluation for roll=" + roll);
    }
}

// --- Result ---
class EligibilityEngineResult {
    final String status;
    final List<String> reasons;

    EligibilityEngineResult(String status, List<String> reasons) {
        this.status = status;
        this.reasons = reasons;
    }
}

// --- Printer ---
class ReportPrinter {
    void print(StudentProfile s, EligibilityEngineResult r) {
        System.out.println("Student: " + s.name + " (CGR=" + String.format("%.2f", s.cgr)
                + ", attendance=" + s.attendancePct + ", credits=" + s.earnedCredits
                + ", flag=" + LegacyFlags.nameOf(s.disciplinaryFlag) + ")");
        System.out.println("RESULT: " + r.status);
        for (String reason : r.reasons)
            System.out.println("- " + reason);
    }
}

// --- Engine ---
class EligibilityEngine {
    private final List<EligibilityRule> rules;
    private final FakeEligibilityStore store;

    EligibilityEngine(List<EligibilityRule> rules, FakeEligibilityStore store) {
        this.rules = rules;
        this.store = store;
    }

    void runAndPrint(StudentProfile s) {
        ReportPrinter p = new ReportPrinter();
        EligibilityEngineResult r = evaluate(s);
        p.print(s, r);
        store.save(s.rollNo, r.status);
    }

    EligibilityEngineResult evaluate(StudentProfile s) {
        List<String> reasons = new ArrayList<>();
        for (EligibilityRule rule : rules) {
            String reason = rule.check(s);
            if (reason != null) {
                reasons.add(reason);
                break;
            }
        }
        String status = reasons.isEmpty() ? "ELIGIBLE" : "NOT_ELIGIBLE";
        return new EligibilityEngineResult(status, reasons);
    }
}
