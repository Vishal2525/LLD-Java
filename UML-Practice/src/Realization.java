

interface PaymentMethod {
    void pay(double amount);
}

class UpiPayment implements PaymentMethod {

    @Override
    public void pay(double amount) {
        System.out.println("Paid by UPI : " + amount);
    }
}

public interface Realization {
    public static void main(String[] args) {
        UpiPayment p=new UpiPayment();
        p.pay(52);
    }
}
