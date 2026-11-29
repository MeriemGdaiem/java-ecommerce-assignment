import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderOperation {

    private static OrderOperation instance;

    private final ArrayList<Order> orders = new ArrayList<>();

    private OrderOperation() {
        loadOrders();
    }

    public static OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        return instance;
    }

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

    public void saveOrders() {
        List<String> lines = new ArrayList<>();
        for (Order o : orders) {
            lines.add(o.toString());
        }
        FileManager.writeLines(FileManager.ORDER_FILE, lines);
    }

    public ArrayList<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public ArrayList<Order> getOrdersByUser(String userId) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getUserId().equals(userId)) {
                result.add(o);
            }
        }
        return result;
    }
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

    public Order addOrder(String userId, String proId, String orderTime) {
        Order order = new Order(generateOrderId(), userId, proId, orderTime);
        orders.add(order);
        saveOrders();
        return order;
    }

    public int deleteAllOrders() {
        int count = orders.size();
        orders.clear();
        saveOrders();
        return count;
    }
}
