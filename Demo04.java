import java.util.*;

/**
 * Demo04 — Ex4: Hostel Fee Calculator (OCP)
 * Compile & run: javac Demo04.java && java Demo04
 */
public class Demo04 {
    public static void main(String[] args) {
        System.out.println("=== Hostel Fee Calculator ===");

        List<RoomPricing> roomPricings = List.of(
                new SingleRoomPricing(),
                new DoubleRoomPricing(),
                new TripleRoomPricing(),
                new DeluxeRoomPricing());

        List<AddOnPricing> addOnPricings = List.of(
                new MessPricing(),
                new LaundryPricing(),
                new GymPricing());

        BookingRequest req = new BookingRequest(LegacyRoomTypes.DOUBLE, List.of(AddOn.LAUNDRY, AddOn.MESS));
        HostelFeeCalculator calc = new HostelFeeCalculator(roomPricings, addOnPricings, new FakeBookingRepo());
        calc.process(req);
    }
}

// --- Enums & Constants ---
enum AddOn {
    MESS, LAUNDRY, GYM
}

class LegacyRoomTypes {
    static final int SINGLE = 1;
    static final int DOUBLE = 2;
    static final int TRIPLE = 3;
    static final int DELUXE = 4;

    static String nameOf(int t) {
        return switch (t) {
            case SINGLE -> "SINGLE";
            case DOUBLE -> "DOUBLE";
            case TRIPLE -> "TRIPLE";
            default -> "DELUXE";
        };
    }
}

// --- Data ---
class BookingRequest {
    final int roomType;
    final List<AddOn> addOns;

    BookingRequest(int roomType, List<AddOn> addOns) {
        this.roomType = roomType;
        this.addOns = addOns;
    }
}

class Money {
    final double amount;

    Money(double amount) {
        this.amount = round2(amount);
    }

    Money plus(Money other) {
        return new Money(this.amount + other.amount);
    }

    private static double round2(double x) {
        return Math.round(x * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("%.2f", amount);
    }
}

// --- Interfaces ---
interface RoomPricing {
    boolean supports(int roomType);

    double basePrice();
}

interface AddOnPricing {
    boolean supports(AddOn addOn);

    double price();
}

// --- Room pricing implementations ---
class SingleRoomPricing implements RoomPricing {
    public boolean supports(int roomType) {
        return roomType == LegacyRoomTypes.SINGLE;
    }

    public double basePrice() {
        return 14000.0;
    }
}

class DoubleRoomPricing implements RoomPricing {
    public boolean supports(int roomType) {
        return roomType == LegacyRoomTypes.DOUBLE;
    }

    public double basePrice() {
        return 15000.0;
    }
}

class TripleRoomPricing implements RoomPricing {
    public boolean supports(int roomType) {
        return roomType == LegacyRoomTypes.TRIPLE;
    }

    public double basePrice() {
        return 12000.0;
    }
}

class DeluxeRoomPricing implements RoomPricing {
    public boolean supports(int roomType) {
        return roomType == LegacyRoomTypes.DELUXE;
    }

    public double basePrice() {
        return 16000.0;
    }
}

// --- Add-on pricing implementations ---
class MessPricing implements AddOnPricing {
    public boolean supports(AddOn addOn) {
        return addOn == AddOn.MESS;
    }

    public double price() {
        return 1000.0;
    }
}

class LaundryPricing implements AddOnPricing {
    public boolean supports(AddOn addOn) {
        return addOn == AddOn.LAUNDRY;
    }

    public double price() {
        return 500.0;
    }
}

class GymPricing implements AddOnPricing {
    public boolean supports(AddOn addOn) {
        return addOn == AddOn.GYM;
    }

    public double price() {
        return 300.0;
    }
}

// --- Repo ---
class FakeBookingRepo {
    void save(String id, BookingRequest req, Money monthly, Money deposit) {
        System.out.println("Saved booking: " + id);
    }
}

// --- Printer ---
class ReceiptPrinter {
    static void print(BookingRequest req, Money monthly, Money deposit) {
        System.out.println("Room: " + LegacyRoomTypes.nameOf(req.roomType) + " | AddOns: " + req.addOns);
        System.out.println("Monthly: " + monthly);
        System.out.println("Deposit: " + deposit);
        System.out.println("TOTAL DUE NOW: " + monthly.plus(deposit));
    }
}

// --- Calculator ---
class HostelFeeCalculator {
    private final List<RoomPricing> roomPricings;
    private final List<AddOnPricing> addOnPricings;
    private final FakeBookingRepo repo;

    HostelFeeCalculator(List<RoomPricing> roomPricings, List<AddOnPricing> addOnPricings, FakeBookingRepo repo) {
        this.roomPricings = roomPricings;
        this.addOnPricings = addOnPricings;
        this.repo = repo;
    }

    void process(BookingRequest req) {
        Money monthly = calculateMonthly(req);
        Money deposit = new Money(5000.00);
        ReceiptPrinter.print(req, monthly, deposit);

        String bookingId = "H-" + (7000 + new Random(1).nextInt(1000));
        repo.save(bookingId, req, monthly, deposit);
    }

    private Money calculateMonthly(BookingRequest req) {
        double base = 16000.0;
        for (RoomPricing rp : roomPricings) {
            if (rp.supports(req.roomType)) {
                base = rp.basePrice();
                break;
            }
        }
        double add = 0.0;
        for (AddOn a : req.addOns) {
            for (AddOnPricing ap : addOnPricings) {
                if (ap.supports(a)) {
                    add += ap.price();
                    break;
                }
            }
        }
        return new Money(base + add);
    }
}
