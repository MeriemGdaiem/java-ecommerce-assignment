import java.util.List;

public class AdminMenu {

    private final IOInterface io = IOInterface.getInstance();
    private final UserOperation userOp = UserOperation.getInstance();
    private final ProductOperation productOp = ProductOperation.getInstance();
    private final OrderOperation orderOp = OrderOperation.getInstance();

    public void run() {
        while (true) {
            io.adminMenu();
            String choice = io.getUserInput("Enter your choice: ").trim();
            switch (choice) {
                case "1":
                    io.browse("Product List", productOp.getProducts(), null, null);
                    break;
                case "2":
                    RegistrationHandler.registerCustomer();
                    break;
                case "3":
                    io.browse("Customer List", userOp.getCustomers(), "customer ID", this::showCustomerDetails);
                    break;
                case "4":
                    io.browse("Order List", orderOp.getOrders(), null, null);
                    break;
                case "5":
                    TestDataGenerator.generate(10, 100);
                    break;
                case "6":
                    StatisticsOperation.generateAllFigures();
                    break;
                case "7":
                    deleteAllData();
                    break;
                case "8":
                    io.printMessage("Logged out.");
                    return;
                default:
                    io.printErrorMessage("Invalid choice. Please enter a number from 1 to 8.");
            }
        }
    }

    private void showCustomerDetails(String customerId) {
        Customer c = userOp.findCustomerById(customerId);
        if (c == null) {
            io.printErrorMessage("No customer with ID '" + customerId + "'.");
            return;
        }
        List<Order> orders = orderOp.getOrdersByUser(c.getUserId());
        double spent = 0;
        for (Order o : orders) {
            Product p = productOp.getProductById(o.getProId());
            if (p != null) {
                spent += p.getProCurrentPrice();
            }
        }
        io.printMessage("\n------ Customer Details ------");
        io.printMessage("User ID        : " + c.getUserId());
        io.printMessage("Username       : " + c.getUserName());
        io.printMessage("Email          : " + c.getUserEmail());
        io.printMessage("Mobile         : " + c.getUserMobile());
        io.printMessage("Registered at  : " + c.getUserRegisterTime());
        io.printMessage("Orders         : " + orders.size());
        io.printMessage(String.format("Total spent    : %.2f", spent));
    }
    private void deleteAllData() {
        String answer = io.getUserInput(
                "This deletes ALL customers and orders (admins and products are kept). Continue? (y/n): ").trim();
        if (answer.equalsIgnoreCase("y")) {
            int customers = userOp.deleteAllCustomers();
            int orders = orderOp.deleteAllOrders();
            io.printMessage("Deleted " + customers + " customers and " + orders + " orders.");
        } else {
            io.printMessage("Cancelled. Nothing was deleted.");
        }
    }
}
