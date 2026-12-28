public class PaymentService {

    public void pay(String type, double amount) {

        if (type.equals("UPI")) {
            if (amount <= 0) {
                throw new IllegalArgumentException();
            }

            System.out.println("Processing UPI");
        }

        else if (type.equals("CARD")) {
            if (amount <= 0) {
                throw new IllegalArgumentException();
            }

            System.out.println("Processing Card");
        }
    }


    public static void main(String[] args) {
        PaymentService paymentService = new PaymentService();
        paymentService.pay("UPI", 1000);
        paymentService.pay("CARD", 2000);
    }
}

