import java.util.*;

public class PricingService {
    private final TaxCalculator taxCalculator;
    private final DiscountCalculator discountCalculator;

    public PricingService(TaxCalculator taxCalculator, DiscountCalculator discountCalculator) {
        this.taxCalculator = taxCalculator;
        this.discountCalculator = discountCalculator;
    }

    public double computeSubtotal(Map<String, MenuItem> menu, List<OrderLine> lines) {
        double subtotal = 0.0;
        for (OrderLine l : lines) {
            MenuItem item = menu.get(l.itemId);
            subtotal += item.price * l.qty;
        }
        return subtotal;
    }

    public double computeTax(String customerType, double subtotal) {
        double taxPct = taxCalculator.taxPercent(customerType);
        return subtotal * (taxPct / 100.0);
    }

    public double getTaxPercent(String customerType) {
        return taxCalculator.taxPercent(customerType);
    }

    public double computeDiscount(String customerType, double subtotal, int distinctLines) {
        return discountCalculator.discountAmount(customerType, subtotal, distinctLines);
    }
}
