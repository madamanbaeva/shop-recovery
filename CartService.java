public class CartService {
    static final int DISCOUNT = 10;

    public int calculateTotal(int price, int count) {
        int sum = price * count;
        return sum - sum * DISCOUNT / 100;
    }
}
