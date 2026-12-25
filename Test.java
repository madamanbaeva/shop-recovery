public class Test {
    public static void main(String[] args) {
        int total = new CartService().calculateTotal(1000, 2);
        System.out.println((total == 1800 ? "OK: " : "FAIL: ") + total);
    }
}
