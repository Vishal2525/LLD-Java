
/*
 * DAY 2: SOLID PRINCIPLES
 * Payment System - Complete Implementation
 */

// ========== ISP: SMALL INTERFACES ==========

interface PaymentMethod {
    boolean pay(double amount);
}

interface RefundablePaymentMethod extends PaymentMethod {
    boolean refund(double amount);
}


// ========== OCP: PAYMENT IMPLEMENTATIONS ==========

class UpiPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing UPI payment: Rs. " + amount);
        return true;
    }
}

class CardPayment implements RefundablePaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing Card payment: Rs. " + amount);
        return true;
    }

    @Override
    public boolean refund(double amount) {
        System.out.println("Refunding Card payment: Rs. " + amount);
        return true;
    }
}

class NetBankingPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing Net Banking payment: Rs. " + amount);
        return true;
    }
}

class WalletPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing Wallet payment: Rs. " + amount);
        return true;
    }
}

class PayPalPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing PayPal payment: Rs. " + amount);
        return true;
    }
}

class GiftCardPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing Gift Card payment: Rs. " + amount);
        return true;
    }

    // No refund() required — ISP
}


// ========== LSP: VALID FAILURE IMPLEMENTATION ==========

class FailingPayment implements PaymentMethod {

    @Override
    public boolean pay(double amount) {
        System.out.println("Payment declined: Rs. " + amount);
        return false;
    }
}


// ========== DIP: PROCESSOR ABSTRACTION ==========

interface PaymentProcessor {
    boolean processPayment(PaymentMethod method, double amount);
}


// ========== SRP: PAYMENT PROCESSING ==========

class DefaultPaymentProcessor implements PaymentProcessor {

    @Override
    public boolean processPayment(PaymentMethod method, double amount) {

        if (method == null || !Double.isFinite(amount) || amount <= 0) {
            System.out.println("Invalid payment details");
            return false;
        }

        return method.pay(amount);
    }
}


// ========== SRP + DIP: ORDER MANAGEMENT ==========

class OrderService {

    private final PaymentProcessor processor;

    public OrderService(PaymentProcessor processor) {
        this.processor = java.util.Objects.requireNonNull(processor);
    }

    public void placeOrder(PaymentMethod method, double amount) {

        boolean success = processor.processPayment(method, amount);

        if (success) {
            System.out.println("Order placed successfully!");
        } else {
            System.out.println("Order not confirmed!");
        }

        System.out.println("----------------------------");
    }
}


// ========== SRP + ISP: REFUND SERVICE ==========

class RefundService {

    public boolean processRefund(RefundablePaymentMethod method, double amount) {

        if (method == null || !Double.isFinite(amount) || amount <= 0) {
            System.out.println("Invalid refund details");
            return false;
        }

        return method.refund(amount);
    }
}


// ========== DIP: FAKE PROCESSOR FOR TESTING ==========

class FakePaymentProcessor implements PaymentProcessor {

    private final boolean shouldSucceed;

    public FakePaymentProcessor(boolean shouldSucceed) {
        this.shouldSucceed = shouldSucceed;
    }

    @Override
    public boolean processPayment(PaymentMethod method, double amount) {
        System.out.println("Fake processor returns: " + shouldSucceed);
        return shouldSucceed;
    }
}


// ========== MAIN CLASS ==========

public class Main {

    public static void main(String[] args) {

        PaymentProcessor processor = new DefaultPaymentProcessor();
        OrderService orderService = new OrderService(processor);

        System.out.println("=== Successful payments ===");

        orderService.placeOrder(new UpiPayment(), 500);

        CardPayment card = new CardPayment();
        orderService.placeOrder(card, 1200);

        orderService.placeOrder(new NetBankingPayment(), 2000);
        orderService.placeOrder(new WalletPayment(), 400);
        orderService.placeOrder(new PayPalPayment(), 650);
        orderService.placeOrder(new GiftCardPayment(), 100);

        System.out.println("=== Failed or invalid payments ===");

        orderService.placeOrder(new FailingPayment(), 300);
        orderService.placeOrder(new UpiPayment(), -100);
        orderService.placeOrder(null, 300);

        System.out.println("=== Refund ===");

        RefundService refundService = new RefundService();

        boolean refunded = refundService.processRefund(card, 250);

        System.out.println("Refund successful: " + refunded);

        System.out.println("=== DIP: Test with fake processor ===");

        OrderService testOrderService =
                new OrderService(new FakePaymentProcessor(false));

        testOrderService.placeOrder(new UpiPayment(), 500);
    }
}
