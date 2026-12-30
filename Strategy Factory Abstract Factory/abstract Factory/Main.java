interface PaymentGateway {
    void pay(double amount);
}

interface RefundService {
    void refund(double amount);
}

// crate razorpay payment gateway and refund service classes
class RazorpayGateway implements PaymentGateway {

    public void pay(double amount) {
        System.out.println("Razorpay payment: " + amount);
    }
}

class RazorpayRefund implements RefundService {

    public void refund(double amount) {
        System.out.println("Razorpay refund: " + amount);
    }
}

// create stripe payment gateway and refund service classes
class StripeGateway implements PaymentGateway {

    public void pay(double amount) {
        System.out.println("Stripe payment: " + amount);
    }
}

class StripeRefund implements RefundService {

    public void refund(double amount) {
        System.out.println("Stripe refund: " + amount);
    }
}

interface PaymentProviderFactory {

    PaymentGateway createGateway();

    RefundService createRefund();
}

// create razorpay factory that implements the payment provider factory interface
class RazorpayFactory implements PaymentProviderFactory {

    public PaymentGateway createGateway() {
        return new RazorpayGateway();
    }

    public RefundService createRefund() {
        return new RazorpayRefund();
    }
}

// create stripe factory that implements the payment provider factory interface
class StripeFactory implements PaymentProviderFactory {

    public PaymentGateway createGateway() {
        return new StripeGateway();
    }

    public RefundService createRefund() {
        return new StripeRefund();
    }
}

// create a transaction service that uses the payment provider factory
class TransactionService {

    private final PaymentGateway gateway;
    private final RefundService refundService;

    public TransactionService(PaymentProviderFactory factory) {
        this.gateway = factory.createGateway();
        this.refundService = factory.createRefund();
    }

    public void pay(double amount) {
        gateway.pay(amount);
    }

    public void refund(double amount) {
        refundService.refund(amount);
    }
}

// client code
public class Main {

    public static void main(String[] args) {

        PaymentProviderFactory factory =
            new RazorpayFactory();

        TransactionService service =
            new TransactionService(factory);

        service.pay(1000);
        service.refund(200);
    }
}