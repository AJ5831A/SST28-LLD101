import java.util.*;

/**
 * Demo01 — Ex1: Student Onboarding Registration (SRP)
 * Compile & run: javac Demo01.java && java Demo01
 */
public class Demo01 {
    public static void main(String[] args) {
        System.out.println("=== Student Onboarding ===");
        FakeDb db = new FakeDb();
        InputParser parser = new InputParser();
        StudentValidator validator = new StudentValidator();
        OnboardingPrinter printer = new OnboardingPrinter();
        OnboardingService svc = new OnboardingService(parser, validator, db, printer);

        String raw = "name=Riya;email=riya@sst.edu;phone=9876543210;program=CSE";
        svc.registerFromRawInput(raw);

        System.out.println();
        System.out.println("-- DB DUMP --");
        System.out.print(TextTable.render3(db));
    }
}

// --- Data ---
class StudentRecord {
    public final String id;
    public final String name;
    public final String email;
    public final String phone;
    public final String program;

    StudentRecord(String id, String name, String email, String phone, String program) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.program = program;
    }

    @Override
    public String toString() {
        return "StudentRecord{id='" + id + "', name='" + name + "', email='" + email + "', phone='" + phone
                + "', program='" + program + "'}";
    }
}

// --- Interfaces ---
interface StudentRepository {
    void save(StudentRecord r);

    int count();
}

// --- Utilities ---
class IdUtil {
    static String nextStudentId(int currentCount) {
        int next = currentCount + 1;
        String num = String.format("%04d", next);
        return "SST-2026-" + num;
    }
}

class InputParser {
    Map<String, String> parse(String raw) {
        Map<String, String> kv = new LinkedHashMap<>();
        String[] parts = raw.split(";");
        for (String p : parts) {
            String[] t = p.split("=", 2);
            if (t.length == 2)
                kv.put(t[0].trim(), t[1].trim());
        }
        return kv;
    }
}

class StudentValidator {
    List<String> validate(Map<String, String> kv) {
        String name = kv.getOrDefault("name", "");
        String email = kv.getOrDefault("email", "");
        String phone = kv.getOrDefault("phone", "");
        String program = kv.getOrDefault("program", "");

        List<String> errors = new ArrayList<>();
        if (name.isBlank())
            errors.add("name is required");
        if (email.isBlank() || !email.contains("@"))
            errors.add("email is invalid");
        if (phone.isBlank() || !phone.chars().allMatch(Character::isDigit))
            errors.add("phone is invalid");
        if (!(program.equals("CSE") || program.equals("AI") || program.equals("SWE")))
            errors.add("program is invalid");
        return errors;
    }
}

// --- Persistence ---
class FakeDb implements StudentRepository {
    private final List<StudentRecord> rows = new ArrayList<>();

    public void save(StudentRecord r) {
        rows.add(r);
    }

    public int count() {
        return rows.size();
    }

    List<StudentRecord> all() {
        return Collections.unmodifiableList(rows);
    }
}

// --- Printing ---
class OnboardingPrinter {
    void printInput(String raw) {
        System.out.println("INPUT: " + raw);
    }

    void printErrors(List<String> errors) {
        System.out.println("ERROR: cannot register");
        for (String e : errors)
            System.out.println("- " + e);
    }

    void printConfirmation(String id, int totalStudents, StudentRecord rec) {
        System.out.println("OK: created student " + id);
        System.out.println("Saved. Total students: " + totalStudents);
        System.out.println("CONFIRMATION:");
        System.out.println(rec);
    }
}

class TextTable {
    static String render3(FakeDb db) {
        StringBuilder sb = new StringBuilder();
        sb.append("| ID             | NAME | PROGRAM |\n");
        for (StudentRecord r : db.all()) {
            sb.append(String.format("| %-14s | %-4s | %-7s |\n", r.id, r.name, r.program));
        }
        return sb.toString();
    }
}

// --- Service ---
class OnboardingService {
    private final InputParser parser;
    private final StudentValidator validator;
    private final StudentRepository repository;
    private final OnboardingPrinter printer;

    OnboardingService(InputParser parser, StudentValidator validator,
            StudentRepository repository, OnboardingPrinter printer) {
        this.parser = parser;
        this.validator = validator;
        this.repository = repository;
        this.printer = printer;
    }

    void registerFromRawInput(String raw) {
        printer.printInput(raw);
        Map<String, String> kv = parser.parse(raw);
        List<String> errors = validator.validate(kv);
        if (!errors.isEmpty()) {
            printer.printErrors(errors);
            return;
        }

        String id = IdUtil.nextStudentId(repository.count());
        StudentRecord rec = new StudentRecord(id,
                kv.getOrDefault("name", ""),
                kv.getOrDefault("email", ""),
                kv.getOrDefault("phone", ""),
                kv.getOrDefault("program", ""));

        repository.save(rec);
        printer.printConfirmation(id, repository.count(), rec);
    }
}
