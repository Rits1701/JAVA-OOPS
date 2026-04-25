import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * ============================================================
 *  ALL 4 OOP PILLARS — Combined Demo
 *  A real-world Order Management System using all 4 pillars
 *  together the way a Tech Lead would design it.
 *
 *  Run (from project root):
 *    javac AllPillarsCombinedDemo.java
 *    java AllPillarsCombinedDemo
 * ============================================================
 *
 *  PILLAR MAP:
 *  ┌──────────────────┬────────────────────────────────────┐
 *  │ Encapsulation    │ Money, Order — private fields,      │
 *  │                  │ behaviour methods, invariants        │
 *  ├──────────────────┼────────────────────────────────────┤
 *  │ Abstraction      │ PaymentGateway (interface),         │
 *  │                  │ BaseDiscountPolicy (abstract class) │
 *  ├──────────────────┼────────────────────────────────────┤
 *  │ Inheritance      │ PercentageDiscount, FixedDiscount   │
 *  │                  │ extend BaseDiscountPolicy           │
 *  ├──────────────────┼────────────────────────────────────┤
 *  │ Polymorphism     │ gateway.charge(), policy.apply()    │
 *  │                  │ — runtime dispatch, no instanceof   │
 *  └──────────────────┴────────────────────────────────────┘
 */
public class AllPillarsCombinedDemo {

    // ═══════════════════════════════════════════════════════
    // ENCAPSULATION: Money — immutable value object
    // ═══════════════════════════════════════════════════════
    record Money(BigDecimal amount) {
        Money {
            Objects.requireNonNull(amount);
            if (amount.compareTo(BigDecimal.ZERO) < 0)
                throw new IllegalArgumentException("Money cannot be negative: " + amount);
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }

        static Money of(double val)    { return new Money(BigDecimal.valueOf(val)); }
        static Money zero()            { return new Money(BigDecimal.ZERO); }

        Money add(Money o)             { return new Money(amount.add(o.amount));                 }
        Money subtract(Money o)        { return new Money(amount.subtract(o.amount).max(BigDecimal.ZERO)); }
        Money multiply(int qty)        { return new Money(amount.multiply(BigDecimal.valueOf(qty))); }
        boolean isGreaterThan(Money o) { return amount.compareTo(o.amount) > 0;                  }

        @Override public String toString() { return "£" + String.format("%.2f", amount); }
    }

    // ═══════════════════════════════════════════════════════
    // ENCAPSULATION: OrderItem — all fields private
    // ═══════════════════════════════════════════════════════
    static class OrderItem {
        private final String name;
        private final int    quantity;
        private final Money  unitPrice;

        public OrderItem(String name, int quantity, Money unitPrice) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
            this.name      = Objects.requireNonNull(name);
            this.quantity  = quantity;
            this.unitPrice = Objects.requireNonNull(unitPrice);
        }

        public String getName()     { return name; }
        public int    getQuantity() { return quantity; }
        public Money  lineTotal()   { return unitPrice.multiply(quantity); }  // behaviour method!

        @Override public String toString() {
            return String.format("  %-20s x%d  @ %-8s = %s", name, quantity, unitPrice, lineTotal());
        }
    }

    // ═══════════════════════════════════════════════════════
    // ABSTRACTION: DiscountPolicy — abstract class (Template Method)
    // INHERITANCE: concrete policies extend this
    // ═══════════════════════════════════════════════════════
    static abstract class DiscountPolicy {
        private final String name;

        protected DiscountPolicy(String name) {
            this.name = Objects.requireNonNull(name);
        }

        // Template Method — skeleton is final
        public final Money apply(Money subtotal) {
            if (!isEligible(subtotal)) {
                System.out.println("    [" + name + "] Not eligible — no discount.");
                return Money.zero();
            }
            Money discount = calculate(subtotal);
            System.out.printf("    [%s] Applied: %s discount on %s%n", name, discount, subtotal);
            return discount;
        }

        protected abstract boolean isEligible(Money subtotal);  // variant
        protected abstract Money   calculate(Money subtotal);   // variant

        public String getName() { return name; }
    }

    // INHERITANCE: PercentageDiscount IS-A DiscountPolicy
    static class PercentageDiscount extends DiscountPolicy {
        private final double percent;
        private final Money  minimumOrder;

        public PercentageDiscount(double percent, double minimumOrder) {
            super(percent + "% Off");
            this.percent      = percent;
            this.minimumOrder = Money.of(minimumOrder);
        }

        @Override protected boolean isEligible(Money subtotal) {
            return subtotal.isGreaterThan(minimumOrder);
        }

        @Override protected Money calculate(Money subtotal) {
            return Money.of(subtotal.amount().doubleValue() * percent / 100.0);
        }
    }

    // INHERITANCE: FixedDiscount IS-A DiscountPolicy
    static class FixedDiscount extends DiscountPolicy {
        private final Money discountAmount;
        private final Money minimumOrder;

        public FixedDiscount(double discount, double minimumOrder) {
            super("£" + String.format("%.0f", discount) + " Off");
            this.discountAmount = Money.of(discount);
            this.minimumOrder   = Money.of(minimumOrder);
        }

        @Override protected boolean isEligible(Money subtotal) {
            return subtotal.isGreaterThan(minimumOrder);
        }

        @Override protected Money calculate(Money subtotal) {
            return discountAmount;
        }
    }

    // INHERITANCE: NoDiscount IS-A DiscountPolicy
    static class NoDiscount extends DiscountPolicy {
        public NoDiscount() { super("No Discount"); }

        @Override protected boolean isEligible(Money subtotal) { return false; }
        @Override protected Money   calculate(Money subtotal)  { return Money.zero(); }
    }

    // ═══════════════════════════════════════════════════════
    // ABSTRACTION: PaymentGateway — interface (pure contract)
    // POLYMORPHISM: runtime dispatch on gateway.charge()
    // ═══════════════════════════════════════════════════════
    interface PaymentGateway {
        String name();
        boolean charge(Money amount, String customerToken);

        // Default method: shared retry logic
        default boolean chargeWithRetry(Money amount, String token, int maxAttempts) {
            for (int i = 1; i <= maxAttempts; i++) {
                if (charge(amount, token)) return true;
                System.out.printf("    [%s] Attempt %d/%d failed, retrying...%n", name(), i, maxAttempts);
            }
            return false;
        }
    }

    static class StripeGateway implements PaymentGateway {
        @Override public String name() { return "Stripe"; }
        @Override public boolean charge(Money amount, String token) {
            System.out.printf("    [Stripe] Charging %s for token: %s → ✅ SUCCESS%n", amount, token);
            return true;
        }
    }

    static class PayPalGateway implements PaymentGateway {
        @Override public String name() { return "PayPal"; }
        @Override public boolean charge(Money amount, String token) {
            System.out.printf("    [PayPal] Charging %s for account: %s → ✅ SUCCESS%n", amount, token);
            return true;
        }
    }

    // ═══════════════════════════════════════════════════════
    // ENCAPSULATION: Order — private state, behaviour methods
    // Uses ABSTRACTION via DiscountPolicy and PaymentGateway
    // ═══════════════════════════════════════════════════════
    static class Order {
        private final String              orderId;
        private final List<OrderItem>     items;
        private final DiscountPolicy      discountPolicy;   // ABSTRACTION
        private       boolean             paid;

        public Order(String orderId, List<OrderItem> items, DiscountPolicy discountPolicy) {
            this.orderId        = Objects.requireNonNull(orderId);
            this.items          = new ArrayList<>(Objects.requireNonNull(items));
            this.discountPolicy = discountPolicy;
            this.paid           = false;
        }

        // Behaviour method — encapsulated calculation
        public Money subtotal() {
            return items.stream().map(OrderItem::lineTotal).reduce(Money.zero(), Money::add);
        }

        public Money discount() {
            return discountPolicy.apply(subtotal());  // POLYMORPHISM
        }

        public Money total() {
            return subtotal().subtract(discount());
        }

        // Behaviour: pay via gateway — POLYMORPHISM
        public boolean pay(PaymentGateway gateway, String token) {
            if (paid) throw new IllegalStateException("Order already paid");
            Money due = total();
            boolean success = gateway.charge(due, token);  // runtime dispatch!
            if (success) {
                paid = true;
                System.out.println("    Order " + orderId + " marked as PAID ✅");
            }
            return success;
        }

        public void printReceipt() {
            System.out.println("╔══ ORDER RECEIPT: " + orderId + " ══════════════════╗");
            items.forEach(System.out::println);
            System.out.printf("  %-31s %s%n", "Subtotal:", subtotal());
            System.out.printf("  %-31s -%s%n", "Discount (" + discountPolicy.getName() + "):", discount());
            System.out.printf("  %-31s %s%n", "TOTAL:", total());
            System.out.println("  Status: " + (paid ? "✅ PAID" : "⏳ UNPAID"));
            System.out.println("╚═══════════════════════════════════════════════╝");
        }
    }

    // ═══════════════════════════════════════════════════════
    // MAIN: brings all 4 pillars together
    // ═══════════════════════════════════════════════════════
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║  ALL 4 OOP PILLARS — Order Management System    ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        // Items — Encapsulation: immutable, validated
        List<OrderItem> items = List.of(
            new OrderItem("Spring Boot in Action",  2, Money.of(34.99)),
            new OrderItem("Effective Java (3rd Ed)",1, Money.of(45.00)),
            new OrderItem("Clean Code",             1, Money.of(29.99))
        );

        // Discount policies — Abstraction + Inheritance
        List<DiscountPolicy> policies = List.of(
            new PercentageDiscount(15, 50.0),   // 15% off if order > £50
            new FixedDiscount(20, 100.0),        // £20 off if order > £100
            new NoDiscount()
        );

        // Payment gateways — Abstraction + Polymorphism
        List<PaymentGateway> gateways = List.of(
            new StripeGateway(),
            new PayPalGateway()
        );

        System.out.println("─── Scenario 1: Percentage Discount + Stripe ───────\n");
        Order order1 = new Order("ORD-001", items, policies.get(0));
        System.out.println("Applying discount:");
        order1.printReceipt();
        System.out.println("\nProcessing payment via Stripe:");
        order1.pay(gateways.get(0), "tok_visa_4242");
        System.out.println();
        order1.printReceipt();

        System.out.println("\n─── Scenario 2: Fixed Discount + PayPal ────────────\n");
        Order order2 = new Order("ORD-002", items, policies.get(1));
        System.out.println("Applying discount:");
        order2.printReceipt();
        System.out.println("\nProcessing payment via PayPal:");
        order2.pay(gateways.get(1), "paypal@customer.com");
        System.out.println();
        order2.printReceipt();

        System.out.println("\n─── Scenario 3: No Discount + small order ──────────\n");
        List<OrderItem> smallOrder = List.of(
            new OrderItem("Java Cheat Sheet PDF", 1, Money.of(9.99))
        );
        Order order3 = new Order("ORD-003", smallOrder, policies.get(0));
        System.out.println("Applying discount (won't qualify — below minimum):");
        order3.printReceipt();
        order3.pay(gateways.get(0), "tok_mastercard_5678");
        System.out.println();
        order3.printReceipt();

        System.out.println("\n─── Pillar Summary ──────────────────────────────────");
        System.out.println("✅ Encapsulation  — Money, OrderItem, Order: all state private, invariants enforced");
        System.out.println("✅ Abstraction    — PaymentGateway (interface), DiscountPolicy (abstract class)");
        System.out.println("✅ Inheritance    — PercentageDiscount, FixedDiscount, NoDiscount extend base");
        System.out.println("✅ Polymorphism   — gateway.charge() and policy.apply() dispatch at runtime");
        System.out.println("   No instanceof checks anywhere — clean OOP design ✨");
    }
}
