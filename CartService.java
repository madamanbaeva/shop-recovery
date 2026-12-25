public class CartService {
    static final int DISCOUNT = 10;

    public int calculateTotal(int price, int count) {
        int sum = price * count;
        return sum - sum * DISCOUNT / 100;
    }

    public int deliveryCost(int total) {
        return total >= 5000 ? 0 : 1000;
    }
}
