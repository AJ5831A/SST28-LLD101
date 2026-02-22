import java.util.*;

/**
 * Demo02 — Ex2: Cafeteria Billing (SRP)
 * Compile & run: javac Demo02.java && java Demo02
 */
public class Demo02 {
    public static void main(String[] args) {
        System.out.println("=== Cafeteria Billing ===");

        TaxCalculator taxCalc = new TaxRules();
        DiscountCalculator discountCalc = new DiscountRules();
        PricingService pricing = new PricingService(taxCalc, discountCalc);
        InvoiceFormatter formatter = new InvoiceFormatter();
        InvoiceStore store = new FileStore();

        CafeteriaSystem sys = new CafeteriaSystem(pricing, formatter, store);
        sys.addToMenu(new MenuItem("M1", "Veg Thali", 80.00));
        sys.addToMenu(new MenuItem("C1", "Coffee", 30.00));
        sys.addToMenu(new MenuItem("S1", "Sandwich", 60.00));

        List<OrderLine> order = List.of(
                new OrderLine("M1", 2),
                new OrderLine("C1", 1));

        sys.checkout("student", order);
    }
}

// --- Data ---
class MenuItem {
    final String id;
    final String name;
    final double price;

    MenuItem(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

class OrderLine {
    final String itemId;
    final int qty;

    OrderLine(String itemId, int qty) {
        this.itemId = itemId;
        this.qty = qty;
    }
}

// --- Interfaces ---
interface TaxCalculator {
    double taxPercent(String customerType);
}

interface DiscountCalculator {
    double discountAmount(String customerType, double subtotal, int distinctLines);
}

interface InvoiceStore {
    void save(String name, String content);

    int countLines(String name);
}

// --- Tax/Discount implementations ---
class TaxRules implements TaxCalculator {
    public double taxPercent(String customerType) {
        if ("student".equalsIgnoreCase(customerType))
            return 5.0;
        if ("staff".equalsIgnoreCase(customerType))
            return 2.0;
        return 8.0;
    }
}

class DiscountRules implements DiscountCalculator {
    public double discountAmount(String customerType, double subtotal, int distinctLines) {
        if ("student".equalsIgnoreCase(customerType)) {
            if (subtotal >= 180.0)
                return 10.0;
            return 0.0;
        }
        if ("staff".equalsIgnoreCase(customerType)) {
            if (distinctLines >= 3)
                return 15.0;
            return 5.0;
        }
        return 0.0;
    }
}

// --- Persistence ---
class FileStore implements InvoiceStore {
    private final Map<String, String> files = new HashMap<>();

    public void save(String name, String content) {
        files.put(name, content);
    }

    public int countLines(String name) {
        String c = files.getOrDefault(name, "");
        if (c.isEmpty())
            return 0;
        return c.split("\n").length;
    }
}

// --- Pricing ---
class PricingService {
    private final TaxCalculator taxCalculator;
    private final DiscountCalculator discountCalculator;

    PricingService(TaxCalculator taxCalculator, DiscountCalculator discountCalculator) {
        this.taxCalculator = taxCalculator;
        this.discountCalculator = discountCalculator;
    }

    double computeSubtotal(Map<String, MenuItem> menu, List<OrderLine> lines) {
        double subtotal = 0.0;
        for (OrderLine l : lines) {
            MenuItem item = menu.get(l.itemId);
            subtotal += item.price * l.qty;
        }
        return subtotal;
    }

    double computeTax(String customerType, double subtotal) {
        return subtotal * (taxCalculator.taxPercent(customerType) / 100.0);
    }

    double getTaxPercent(String customerType) {
        return taxCalculator.taxPercent(customerType);
    }

    double computeDiscount(String customerType, double subtotal, int distinctLines) {
        return discountCalculator.discountAmount(customerType, subtotal, distinctLines);
    }
}

// --- Formatter ---
class InvoiceFormatter {
    String format(String invoiceId, Map<String, MenuItem> menu, List<OrderLine> lines,
            double subtotal, double taxPct, double tax, double discount, double total) {
        StringBuilder out = new StringBuilder();
        out.append("Invoice# ").append(invoiceId).append("\n");
        for (OrderLine l : lines) {
            MenuItem item = menu.get(l.itemId);
            double lineTotal = item.price * l.qty;
            out.append(String.format("- %s x%d = %.2f\n", item.name, l.qty, lineTotal));
        }
        out.append(String.format("Subtotal: %.2f\n", subtotal));
        out.append(String.format("Tax(%.0f%%): %.2f\n", taxPct, tax));
        out.append(String.format("Discount: -%.2f\n", discount));
        out.append(String.format("TOTAL: %.2f\n", total));
        return out.toString();
    }
}

// --- System ---
class CafeteriaSystem {
    private final Map<String, MenuItem> menu = new LinkedHashMap<>();
    private final PricingService pricingService;
    private final InvoiceFormatter formatter;
    private final InvoiceStore store;
    private int invoiceSeq = 1000;

    CafeteriaSystem(PricingService pricingService, InvoiceFormatter formatter, InvoiceStore store) {
        this.pricingService = pricingService;
        this.formatter = formatter;
        this.store = store;
    }

    void addToMenu(MenuItem i) {
        menu.put(i.id, i);
    }

    void checkout(String customerType, List<OrderLine> lines) {
        String invId = "INV-" + (++invoiceSeq);
        double subtotal = pricingService.computeSubtotal(menu, lines);
        double taxPct = pricingService.getTaxPercent(customerType);
        double tax = pricingService.computeTax(customerType, subtotal);
        double discount = pricingService.computeDiscount(customerType, subtotal, lines.size());
        double total = subtotal + tax - discount;

        String printable = formatter.format(invId, menu, lines, subtotal, taxPct, tax, discount, total);
        System.out.print(printable);

        store.save(invId, printable);
        System.out.println("Saved invoice: " + invId + " (lines=" + store.countLines(invId) + ")");
    }
}
