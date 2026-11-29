import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public final class StatisticsOperation {

    private static final String FIGURE_DIR = FileManager.DATA_DIR + "/figures/";

    private StatisticsOperation() {
    }

    public static void generateAllFigures() {
        ProductOperation productOp = ProductOperation.getInstance();
        List<Order> orders = OrderOperation.getInstance().getOrders();

        double revenue = 0;
        for (Order o : orders) {
            Product p = productOp.getProductById(o.getProId());
            if (p != null) {
                revenue += p.getProCurrentPrice();
            }
        }
        System.out.println("\n====== Summary ======");
        System.out.println("Products : " + productOp.getProducts().size());
        System.out.println("Customers: " + UserOperation.getInstance().getCustomers().size());
        System.out.println("Orders   : " + orders.size());
        System.out.printf("Revenue  : %.2f%n", revenue);

        ChartUtil.showBarChart("Number of products per category", productOp.countByCategory(),
                FIGURE_DIR + "products_per_category.png");
        ChartUtil.showPieChart("Products by discount group", productOp.countByDiscountGroup(),
                FIGURE_DIR + "discount_groups.png");
        ChartUtil.showBarChart("Top 10 products by likes", productOp.topLiked(10),
                FIGURE_DIR + "top_liked_products.png");
        ChartUtil.showBarChart("Orders per month", ordersPerMonth(orders), FIGURE_DIR + "orders_per_month.png");
        ChartUtil.showBarChart("Revenue per category", spendingPerCategory(orders), FIGURE_DIR + "revenue_per_category.png");
    }

    public static void generateConsumptionFigures(Customer customer) {
        List<Order> orders = OrderOperation.getInstance().getOrdersByUser(customer.getUserId());
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet, so there is nothing to show.");
            return;
        }
        String prefix = FIGURE_DIR + customer.getUserName() + "_";
        ChartUtil.showBarChart("Your spending per month", spendingPerMonth(orders), prefix + "spending_per_month.png");
        ChartUtil.showPieChart("Your spending per category", spendingPerCategory(orders), prefix + "spending_per_category.png");
    }

    private static Map<String, Double> ordersPerMonth(List<Order> orders) {
        Map<YearMonth, Double> counts = new TreeMap<>();
        for (Order o : orders) {
            LocalDateTime t = TimeUtil.parse(o.getOrderTime());
            if (t != null) {
                counts.merge(YearMonth.from(t), 1.0, Double::sum);
            }
        }
        return toLabelled(counts);
    }

    private static Map<String, Double> spendingPerMonth(List<Order> orders) {
        Map<YearMonth, Double> sums = new TreeMap<>();
        for (Order o : orders) {
            LocalDateTime t = TimeUtil.parse(o.getOrderTime());
            Product p = ProductOperation.getInstance().getProductById(o.getProId());
            if (t != null && p != null) {
                sums.merge(YearMonth.from(t), p.getProCurrentPrice(), Double::sum);
            }
        }
        return toLabelled(sums);
    }

    private static Map<String, Double> spendingPerCategory(List<Order> orders) {
        Map<String, Double> sums = new TreeMap<>();
        for (Order o : orders) {
            Product p = ProductOperation.getInstance().getProductById(o.getProId());
            if (p != null) {
                sums.merge(p.getProCategory(), p.getProCurrentPrice(), Double::sum);
            }
        }
        return sums;
    }

    private static Map<String, Double> toLabelled(Map<YearMonth, Double> byMonth) {
        Map<String, Double> labelled = new LinkedHashMap<>();
        for (Map.Entry<YearMonth, Double> e : byMonth.entrySet()) {
            labelled.put(e.getKey().toString(), e.getValue()); 
        }
        return labelled;
    }
}
