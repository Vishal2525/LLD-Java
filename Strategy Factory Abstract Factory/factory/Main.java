// naive approach
// class PaymentService {

//     public void pay(String type, double amount) {

//         if (type.equals("UPI")) {
//             System.out.println("Paid using UPI");

//         } else if (type.equals("CARD")) {
//             System.out.println("Paid using Card");

//         } else if (type.equals("WALLET")) {
//             System.out.println("Paid using Wallet");

//         } else {
//             throw new IllegalArgumentException(
//                 "Invalid payment method"
//             );
//         }
//     }
// }


// define the common behavior for all payment strategies
interface PaymentStrategy {
    void pay(double amount);
}

// create indiviadual classes for each payment strategy
class UPIPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("UPI payment: " + amount);
    }
}

class CardPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Card payment: " + amount);
    }
}

class WalletPayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Wallet payment: " + amount);
    }
}

class PaymentFactory {

    public static PaymentStrategy create(String type) {

        return switch (type.toUpperCase()) {

            case "UPI" -> new UPIPayment();

            case "CARD" -> new CardPayment();

            case "WALLET" -> new WalletPayment();

            default -> throw new IllegalArgumentException(
                "Unsupported payment type: " + type
            );
        };
    }
}

// create a context class that uses the payment strategy
class PaymentService {

    private final PaymentStrategy strategy;

    public PaymentService(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void checkout(double amount) {
        strategy.pay(amount);
    }
}

// client code
public class Main {

    public static void main(String[] args) {

        String type = "UPI";

        PaymentStrategy strategy =
            PaymentFactory.create(type);

        PaymentService service =
            new PaymentService(strategy);

        service.checkout(500);
    }
}