import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class TestDataGenerator {

    public static final String TEST_PASSWORD = "test123";

    private static final String[] FIRST = {"emma", "liam", "olivia", "noah", "ava", "lucas", "mia", "ethan", "zoe", "jack"};
    private static final String[] LAST = {"clark", "young", "king", "scott", "green", "adams", "baker", "hill", "ward", "cole"};

    private TestDataGenerator() {
    }

    public static void generate(int customerCount, int orderCount) {
        UserOperation userOp = UserOperation.getInstance();
        ProductOperation productOp = ProductOperation.getInstance();
        OrderOperation orderOp = OrderOperation.getInstance();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        List<Product> products = productOp.getProducts();
        if (products.isEmpty()) {
            System.out.println("Error: there are no products, so orders cannot be generated.");
            return;
        }

        List<Customer> created = new ArrayList<>();
        for (int i = 0; i < customerCount; i++) {
            String name = uniqueName(userOp);
            LocalDateTime registered = LocalDateTime.now().minusDays(random.nextInt(30, 365));
            String mobile = "04" + String.format("%08d", random.nextInt(100_000_000));
            if (userOp.registerUser(name, TEST_PASSWORD, name + "@example.com", mobile, TimeUtil.format(registered))) {
                created.add((Customer) userOp.findByUserName(name));
            }
        }
        if (created.isEmpty()) {
            System.out.println("Error: could not create any customer.");
            return;
        }

        List<LocalDateTime> times = new ArrayList<>();
        List<Customer> buyers = new ArrayList<>();
        for (int i = 0; i < orderCount; i++) {
            Customer buyer = created.get(random.nextInt(created.size()));
            buyers.add(buyer);
            times.add(TimeUtil.randomSince(TimeUtil.parse(buyer.getUserRegisterTime())));
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < orderCount; i++) {
            order.add(i);
        }
        Collections.sort(order, (a, b) -> times.get(a).compareTo(times.get(b)));
        for (int index : order) {
            Product p = products.get(random.nextInt(products.size()));
            orderOp.addOrder(buyers.get(index).getUserId(), p.getProId(), TimeUtil.format(times.get(index)));
        }

        System.out.println("Generated " + created.size() + " customers and " + orderCount + " orders.");
        System.out.println("All generated customers use the password '" + TEST_PASSWORD + "'.");
    }
    private static String uniqueName(UserOperation userOp) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String name = FIRST[random.nextInt(FIRST.length)] + "_" + LAST[random.nextInt(LAST.length)];
        while (userOp.checkUsernameExist(name)) {
            name += (char) ('a' + random.nextInt(26));
        }
        return name;
    }
}
