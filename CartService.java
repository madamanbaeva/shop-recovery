public class CartService {
    static final int DISCOUNT = 50;

    public int calculateTotal(int price, int count) {
        int sum = price * count;
        return sum - sum * DISCOUNT / 100;
    }

    public int deliveryCost(int total) {
        if (total <= 0) return 0;
        return total >= 10000 ? 0 : 700;
    }
}
