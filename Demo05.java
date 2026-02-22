import java.nio.charset.StandardCharsets;

/**
 * Demo05 — Ex5: Export Demo (LSP)
 * Compile & run: javac Demo05.java && java Demo05
 */
public class Demo05 {
    public static void main(String[] args) {
        System.out.println("=== Export Demo ===");

        ExportRequest req = new ExportRequest("Weekly Report", SampleData.longBody());
        Exporter pdf = new PdfExporter();
        Exporter csv = new CsvExporter();
        Exporter json = new JsonExporter();

        System.out.println("PDF: " + format(pdf.export(req)));
        System.out.println("CSV: " + format(csv.export(req)));
        System.out.println("JSON: " + format(json.export(req)));
    }

    private static String format(ExportResult r) {
        if (!r.isSuccess())
            return "ERROR: " + r.error;
        return "OK bytes=" + r.bytes.length;
    }
}

// --- Data ---
class ExportRequest {
    final String title;
    final String body;

    ExportRequest(String title, String body) {
        this.title = title;
        this.body = body;
    }
}

class ExportResult {
    final String contentType;
    final byte[] bytes;
    final String error;

    ExportResult(String contentType, byte[] bytes) {
        this.contentType = contentType;
        this.bytes = bytes;
        this.error = null;
    }

    ExportResult(String error) {
        this.contentType = null;
        this.bytes = new byte[0];
        this.error = error;
    }

    boolean isSuccess() {
        return error == null;
    }
}

class SampleData {
    static String longBody() {
        return "Name,Score\nAyaan,82\nRiya,91\n";
    }
}

// --- Base class ---
abstract class Exporter {
    abstract ExportResult export(ExportRequest req);
}

// --- Implementations ---
class PdfExporter extends Exporter {
    @Override
    ExportResult export(ExportRequest req) {
        if (req.body != null && req.body.length() > 20) {
            return new ExportResult("PDF cannot handle content > 20 chars");
        }
        String fakePdf = "PDF(" + req.title + "):" + req.body;
        return new ExportResult("application/pdf", fakePdf.getBytes(StandardCharsets.UTF_8));
    }
}

class CsvExporter extends Exporter {
    @Override
    ExportResult export(ExportRequest req) {
        String body = req.body == null ? "" : req.body.replace("\n", " ").replace(",", " ");
        String csv = "title,body\n" + req.title + "," + body + "\n";
        return new ExportResult("text/csv", csv.getBytes(StandardCharsets.UTF_8));
    }
}

class JsonExporter extends Exporter {
    @Override
    ExportResult export(ExportRequest req) {
        String json = "{\"title\":\"" + escape(req.title) + "\",\"body\":\"" + escape(req.body) + "\"}";
        return new ExportResult("application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private String escape(String s) {
        if (s == null)
            return "";
        return s.replace("\"", "\\\"");
    }
}
