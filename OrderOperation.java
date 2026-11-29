import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Business logic for orders: loading/saving order.txt and looking orders up.
 * Singleton, so the whole program shares one order list.
 */
public class OrderOperation {

    private static OrderOperation instance;

    private final ArrayList<Order> orders = new ArrayList<>();

    private OrderOperation() {
        loadOrders();
    }

    /**
     * Returns the single shared instance.
     *
     * @return the instance
     */
    public static OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        return instance;
    }

    /** Reads order.txt. */
    private void loadOrders() {
        orders.clear();
        for (String line : FileManager.readLines(FileManager.ORDER_FILE)) {
            Map<String, String> f = FileManager.parseLine(line);
            if (f.containsKey("order_id") && f.containsKey("user_id") && f.containsKey("pro_id")) {
                orders.add(new Order(f.get("order_id"), f.get("user_id"), f.get("pro_id"),
                        f.getOrDefault("order_time", "")));
            }
        }
    }

    /** Writes the whole order list back to order.txt. */
    public void saveOrders() {
        List<String> lines = new ArrayList<>();
        for (Order o : orders) {
            lines.add(o.toString());
        }
        FileManager.writeLines(FileManager.ORDER_FILE, lines);
    }

    /**
     * Returns all orders in file order.
     *
     * @return a new list of orders
     */
    public ArrayList<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    /**
     * Returns the orders of one user.
     *
     * @param userId the user id
     * @return the user's orders (oldest first, as stored)
     */
    public ArrayList<Order> getOrdersByUser(String userId) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getUserId().equals(userId)) {
                result.add(o);
            }
        }
        return result;
    }

    /**
     * Generates the next order id: {@code o_} followed by 5 digits, one more than the largest id in use.
     *
     * @return a new unique order id
     */
    public String generateOrderId() {
        int max = 0;
        for (Order o : orders) {
            try {
                max = Math.max(max, Integer.parseInt(o.getOrderId().substring(2)));
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // ignore ids in an unexpected format
            }
        }
        return String.format("o_%05d", max + 1);
    }

    /**
     * Creates a new order, stores it and saves the file.
     *
     * @param userId    id of the customer
     * @param proId     id of the product
     * @param orderTime time in {@code dd-MM-yyyy_HH:mm:ss}
     * @return the new order
     */
    public Order addOrder(String userId, String proId, String orderTime) {
        Order order = new Order(generateOrderId(), userId, proId, orderTime);
        orders.add(order);
        saveOrders();
        return order;
    }

    /**
     * Deletes every order.
     *
     * @return how many orders were removed
     */
    public int deleteAllOrders() {
        int count = orders.size();
        orders.clear();
        saveOrders();
        return count;
    }
}
