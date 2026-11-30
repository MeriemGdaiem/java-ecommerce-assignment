import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ProductOperation {

    private static ProductOperation instance;

    private final ArrayList<Product> products = new ArrayList<>();

    private ProductOperation() {
        loadProducts();
    }
    public static ProductOperation getInstance() {
        if (instance == null) {
            instance = new ProductOperation();
        }
        return instance;
    }
    private void loadProducts() {
        products.clear();
        for (String line : FileManager.readLines(FileManager.PRODUCT_FILE)) {
            Map<String, String> f = FileManager.parseLine(line);
                Map<String, String> f = FileManager.parseLine(line);
        if (!f.keySet().containsAll(java.util.Arrays.asList("pro_id", "pro_model", "pro_category",
                "pro_name", "pro_current_price", "pro_raw_price", "pro_discount", "pro_likes_count"))) {
            System.out.println("Warning: skipped product line with missing fields: " + line);
            continue;
    }

            try {
                products.add(new Product(f.get("pro_id"), f.get("pro_model"), f.get("pro_category"),
                        f.get("pro_name"), Double.parseDouble(f.get("pro_current_price")),
                        Double.parseDouble(f.get("pro_raw_price")), Double.parseDouble(f.get("pro_discount")),
                        Integer.parseInt(f.get("pro_likes_count"))));
            } catch (NumberFormatException | NullPointerException e) {
                System.out.println("Warning: skipped invalid product line: " + line);
            }
        }
    }
    public ArrayList<Product> getProducts() {
        return new ArrayList<>(products);
    }
    public Product getProductById(String proId) {
        for (Product p : products) {
            if (p.getProId().equals(proId)) {
                return p;
            }
        }
        return null;
    }
    public ArrayList<Product> getProductListByKeyword(String keyword) {
        String k = keyword.toLowerCase(Locale.ROOT);
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getProName().toLowerCase(Locale.ROOT).contains(k)
                    || p.getProModel().toLowerCase(Locale.ROOT).contains(k)
                    || p.getProCategory().toLowerCase(Locale.ROOT).contains(k)) {
                result.add(p);
            }
        }
        return result;
    }
    public Map<String, Double> countByCategory() {
        Map<String, Double> map = new TreeMap<>();
        for (Product p : products) {
            map.merge(p.getProCategory(), 1.0, Double::sum);
        }
        return map;
    }
    public Map<String, Double> countByDiscountGroup() {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("No discount", 0.0);
        map.put("1-10%", 0.0);
        map.put("11-20%", 0.0);
        map.put("21-30%", 0.0);
        map.put("Over 30%", 0.0);
        for (Product p : products) {
            double d = p.getProDiscount();
            String key = d <= 0 ? "No discount" : d <= 10 ? "1-10%" : d <= 20 ? "11-20%" : d <= 30 ? "21-30%" : "Over 30%";
            map.merge(key, 1.0, Double::sum);
        }
        map.values().removeIf(v -> v == 0.0);
        return map;
    }

    public Map<String, Double> topLiked(int n) {
        List<Product> sorted = new ArrayList<>(products);
        sorted.sort(Comparator.comparingInt(Product::getProLikesCount).reversed());
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(n, sorted.size()); i++) {
            map.put(sorted.get(i).getProName(), (double) sorted.get(i).getProLikesCount());
        }
        return map;
    }
}
