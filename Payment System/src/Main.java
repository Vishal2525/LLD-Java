
class OrderService {

    // method of order service
    public void placeOrder(String paymentMethod, double amount) {

        // Step 1: Validate amount
        if (amount <= 0) {
            System.out.println("Invalid amount: " + amount);
            return;
        }

        // Step 2: Process payment
        if (paymentMethod.equals("UPI")) {
            System.out.println("Processing UPI payment of Rs. " + amount);
        }
        else if (paymentMethod.equals("CARD")) {
            System.out.println("Processing CARD payment of Rs. " + amount);
        }
        else if (paymentMethod.equals("NET_BANKING")) {
            System.out.println("Processing NET BANKING payment of Rs. " + amount);
        }
        else {
            System.out.println("Invalid payment method: " + paymentMethod);
            return;
        }

        // Step 3: Confirm order
        System.out.println("Order placed successfully!");
        System.out.println("---------------------------");
    }
}

public class Main {
    public static void main(String[] args) {

        OrderService order = new OrderService();

        // Valid test cases
        order.placeOrder("UPI", 500);
        order.placeOrder("CARD", 1200);
        order.placeOrder("NET_BANKING", 2000);

        // Invalid test cases
        order.placeOrder("UPI", -100);
        order.placeOrder("CASH", 300);
    }
}
