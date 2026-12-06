
import java.util.HashMap;
import java.util.Map;

// 1. Strategy Interface
interface PaymentMethod {
    boolean pay(double amount);
}

// 2. Concrete Strategies
class UPIPayment implements PaymentMethod {
    @Override
    public boolean pay(double amount) {
        System.out.println("UPI payment: Rs. " + amount);
        return true;
    }
}

class CardPayment implements PaymentMethod {
    @Override
    public boolean pay(double amount) {
        System.out.println("Card payment: Rs. " + amount);
        return true;
    }
}

class NetBankingPayment implements PaymentMethod {
    @Override
    public boolean pay(double amount) {
        System.out.println("Net Banking payment: Rs. " + amount);
        return true;
    }
}

class WalletPayment implements PaymentMethod{
    @Override 
    public boolean pay(double amount){
        System.out.println("Wallet payment: Rs. "+ amount);
        return true;
    }
}

// 3. Payment Service
class PaymentService {

    private Map<String, PaymentMethod> methods=new HashMap<>();

    public PaymentService(Map<String, PaymentMethod> methods) {
        this.methods = methods;
    }

    public boolean processPayment(String type, double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Invalid amount!");
            return false;
        }

        PaymentMethod method = methods.get(type);

        if (method == null) {
            System.out.println("Unsupported payment method!");
            return false;
        }

        return method.pay(amount);
    }
}

// 4. Order Service
class OrderService {

    private final PaymentService paymentService;

    public OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public void placeOrder(String type, double amount) {

        boolean success = paymentService.processPayment(type, amount);

        if (success) {
            System.out.println("Order placed successfully!");
        } else {
            System.out.println("Order failed!");
        }

        System.out.println("------------------------");
    }
}

// 5. Main user Interface
public class orderSystem {
    public static void main(String[] args) {

        Map<String, PaymentMethod> methods = new HashMap<>();

        methods.put("UPI", new UPIPayment());
        methods.put("CARD", new CardPayment());
        methods.put("NET_BANKING", new NetBankingPayment());
        methods.put("Wallet",new WalletPayment());

        PaymentService paymentService = new PaymentService(methods);
        OrderService order = new OrderService(paymentService);

        // Same OrderService, different payment methods
        order.placeOrder("UPI", 500);
        order.placeOrder("CARD", 1200);
        order.placeOrder("NET_BANKING", 2000);
        order.placeOrder("Wallet", 1500);
       



        // Invalid cases
        order.placeOrder("UPI", -100);
        order.placeOrder("CASH", 300);
    }
}
