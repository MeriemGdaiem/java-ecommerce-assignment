import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ProductOperation {
    private static ProductOperation instance;
    
    private ProductOperation() {}
    
    public static ProductOperation getInstance() {
        if (instance == null) {
            instance = new ProductOperation();
        }
        return instance;
    }

    public List<Product> extractProductsFromFiles() {
        List<Product> productList = new ArrayList<>();
        try {
            File file = new File("data/products.txt");
            if (!file.exists()) return productList;

            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.replace("{", "").replace("}", "").replace("\"", "").split(",");
                
                String proId = parts[0].split(":")[1].trim();
                String proModel = parts[1].split(":")[1].trim();
                String proCategory = parts[2].split(":")[1].trim();
                String proName = parts[3].split(":")[1].trim();
                double currentPrice = Double.parseDouble(parts[4].split(":")[1].trim());
                double rawPrice = Double.parseDouble(parts[5].split(":")[1].trim());
                double discount = Double.parseDouble(parts[6].split(":")[1].trim());
                int likes = Integer.parseInt(parts[7].split(":")[1].trim());

                productList.add(new Product(proId, proModel, proCategory, proName, currentPrice, rawPrice, discount, likes));
            }
            scanner.close();
        } catch (Exception e) {
            System.out.println("Error reading products: " + e.getMessage());
        }
        return productList;
    }

    public ProductListResult getProductList(int pageNumber) {
        List<Product> allProducts = extractProductsFromFiles();
        int totalProducts = allProducts.size();
        int totalPages = (int) Math.ceil((double) totalProducts / 10);
        
        if (totalPages == 0) totalPages = 1;

        int startIndex = (pageNumber - 1) * 10;
        int endIndex = Math.min(startIndex + 10, totalProducts);

        List<Product> pageList = new ArrayList<>();
        if (startIndex < totalProducts) {
            pageList = allProducts.subList(startIndex, endIndex);
        }

        return new ProductListResult(pageList, pageNumber, totalPages);
    }

    // Helper class for pagination
    public static class ProductListResult {
        public List<Product> list;
        public int currentPage;
        public int totalPages;

        public ProductListResult(List<Product> list, int currentPage, int totalPages) {
            this.list = list;
            this.currentPage = currentPage;
            this.totalPages = totalPages;
        }
    }
}