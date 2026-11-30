import java.util.List;

public class CustomerMenu {

    private final IOInterface io = IOInterface.getInstance();
    private final UserOperation userOp = UserOperation.getInstance();
    private final ProductOperation productOp = ProductOperation.getInstance();
    private final OrderOperation orderOp = OrderOperation.getInstance();
    private final Customer customer;

    public CustomerMenu(Customer customer) {
        this.customer = customer;
    }
    public void run() {
        while (true) {
            io.customerMenu();
            String choice = io.getUserInput("Enter your choice: ").trim();
            switch (choice) {
                case "1":
                    showProfile();
                    break;
                case "2":
                    updateProfile();
                    break;
                case "3":
                    showProducts();
                    break;
                case "4":
                    io.browse("Order History", orderOp.getOrdersByUser(customer.getUserId()), null, null);
                    break;
                case "5":
                    StatisticsOperation.generateConsumptionFigures(customer);
                    break;
                case "6":
                    io.printMessage("Logged out.");
                    return;
                default:
                    io.printErrorMessage("Invalid choice. Please enter a number from 1 to 6.");
            }
        }
    }

    private void showProfile() {
        io.printMessage("\n------ Your Profile ------");
        io.printMessage("User ID        : " + customer.getUserId());
        io.printMessage("Username       : " + customer.getUserName());
        io.printMessage("Email          : " + customer.getUserEmail());
        io.printMessage("Mobile         : " + customer.getUserMobile());
        io.printMessage("Registered at  : " + customer.getUserRegisterTime());
    }

    private void updateProfile() {
        io.printMessage("\n------ Update Profile ------");
        io.printMessage("1. Username");
        io.printMessage("2. Password");
        io.printMessage("3. Email");
        io.printMessage("4. Mobile");
        io.printMessage("5. Back");
        String choice = io.getUserInput("Enter your choice: ").trim();
        String value;
        boolean ok;
        String error;
        switch (choice) {
            case "1":
                value = io.getUserInput("Enter new username: ").trim();
                ok = userOp.updateUserName(customer, value);
                error = "Username needs at least 5 letters/underscores and must not be taken.";
                break;
            case "2":
                value = io.getUserInput("Enter new password: ").trim();
                ok = userOp.updatePassword(customer, value);
                error = "Password needs at least 5 characters with a letter and a digit, and no spaces.";
                break;
            case "3":
                value = io.getUserInput("Enter new email: ").trim();
                ok = userOp.updateEmail(customer, value);
                error = "Email must look like name@example.com.";
                break;
            case "4":
                value = io.getUserInput("Enter new mobile: ").trim();
                ok = userOp.updateMobile(customer, value);
                error = "Mobile must be 10 digits and start with 03 or 04.";
                break;
            case "5":
                return;
            default:
                io.printErrorMessage("Invalid choice.");
                return;
        }
        if (ok) {
            io.printMessage("Profile updated.");
        } else {
            io.printErrorMessage(error + " Nothing was changed.");
        }
    }

    private void showProducts() {
        String keyword = io.getUserInput("Enter a keyword to search (or press Enter to show all): ").trim();
        List<Product> list = keyword.isEmpty() ? productOp.getProducts() : productOp.getProductListByKeyword(keyword);
        io.browse(keyword.isEmpty() ? "Product List" : "Search Results", list, "product ID", "buy it", this::buyProduct);
    }

    private void buyProduct(String productId) {
        Product product = productOp.getProductById(productId.toLowerCase());
        if (product == null) {
            io.printErrorMessage("No product with ID '" + productId + "'.");
            return;
        }
        String answer = io.getUserInput(String.format("Buy '%s' for %.2f? (y/n): ",
                product.getProName(), product.getProCurrentPrice())).trim();
        if (answer.equalsIgnoreCase("y")) {
            Order order = orderOp.addOrder(customer.getUserId(), product.getProId(), TimeUtil.now());
            io.printMessage("Order placed successfully: " + order);
        } else {
            io.printMessage("Cancelled. No order was placed.");
        }
    }
}
