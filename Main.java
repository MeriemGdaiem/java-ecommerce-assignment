public class Main {
    public static void main(String[] args) {
        IOInterface io = IOInterface.getInstance();
        UserOperation userOp = UserOperation.getInstance();
        CustomerOperation customerOp = CustomerOperation.getInstance();
        AdminOperation adminOp = AdminOperation.getInstance();
        ProductOperation productOp = ProductOperation.getInstance();

        // Ensure default admin exists on startup
        adminOp.registerAdmin();

        boolean running = true;

        while (running) {
            int choice = io.displayMainMenu();

            switch (choice) {
                case 1: // LOGIN
                    String username = io.getStringInput("Enter username: ");
                    String password = io.getStringInput("Enter password: ");
                    
                    User loggedInUser = userOp.login(username, password);
                    
                    if (loggedInUser != null) {
                        io.printMessage("Login successful. Welcome, " + loggedInUser.getUserName() + "!");
                        
                        if (loggedInUser instanceof Admin) {
                            runAdminMenu(io, adminOp, productOp, customerOp);
                        } else {
                            runCustomerMenu(io, loggedInUser, productOp);
                        }
                    } else {
                        io.printError("Invalid username or password.");
                    }
                    break;

                case 2: // REGISTER
                    io.printMessage("\n--- Register New Customer ---");
                    String newUser = io.getStringInput("Enter username: ");
                    String newPass = io.getStringInput("Enter password: ");
                    String newEmail = io.getStringInput("Enter email: ");
                    String newMobile = io.getStringInput("Enter mobile (e.g. 0412345678): ");

                    boolean success = customerOp.registerCustomer(newUser, newPass, newEmail, newMobile);
                    if (success) {
                        io.printMessage("Registration successful! You can now log in.");
                    } else {
                        io.printError("Registration failed. Please check your details and try again.");
                    }
                    break;

                case 3: // QUIT
                    io.printMessage("Exiting system. Goodbye!");
                    running = false;
                    break;

                default:
                    io.printError("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }

    // --- ADMIN MENU LOGIC ---
    private static void runAdminMenu(IOInterface io, AdminOperation adminOp, ProductOperation productOp, CustomerOperation customerOp) {
        boolean adminRunning = true;
        
        while (adminRunning) {
            int choice = io.displayAdminMenu();
            
            switch (choice) {
                case 1: // Show products with pagination
                    int page = 1;
                    boolean viewingProducts = true;
                    while (viewingProducts) {
                        ProductOperation.ProductListResult result = productOp.getProductList(page);
                        io.printMessage("\n===== Product List (Page " + result.currentPage + "/" + result.totalPages + ") =====");
                        
                        if (result.list.isEmpty()) {
                            io.printMessage("No products found.");
                        } else {
                            for (Product p : result.list) {
                                io.printMessage(p.toString());
                            }
                        }
                        
                        String nav = io.getStringInput("Enter 'n' for next, 'p' for previous, or 'b' to go back: ");
                        if (nav.equalsIgnoreCase("n") && page < result.totalPages) page++;
                        else if (nav.equalsIgnoreCase("p") && page > 1) page--;
                        else if (nav.equalsIgnoreCase("b")) viewingProducts = false;
                    }
                    break;
                    
                case 2: // Add customers
                    io.printMessage("\n--- Add New Customer ---");
                    String cUser = io.getStringInput("Enter username: ");
                    String cPass = io.getStringInput("Enter password: ");
                    String cEmail = io.getStringInput("Enter email: ");
                    String cMobile = io.getStringInput("Enter mobile: ");
                    if (customerOp.registerCustomer(cUser, cPass, cEmail, cMobile)) {
                        io.printMessage("Customer added successfully.");
                    } else {
                        io.printError("Failed to add customer.");
                    }
                    break;
                    
                case 3: // Show customers (Simplified for now)
                    io.printMessage("Showing customers feature requires CustomerListResult implementation.");
                    break;
                    
                case 4:
                    io.printMessage("Showing orders feature requires OrderOperation implementation.");
                    break;
                    
                case 5:
                    io.printMessage("Generating test data... (This will be your next task).");
                    break;
                    
                case 6:
                    io.printMessage("Generating statistics... (This will be your next task).");
                    break;
                    
                case 7:
                    String confirm = io.getStringInput("Are you sure you want to delete all data? (yes/no): ");
                    if (confirm.equalsIgnoreCase("yes")) {
                        // Clear the files
                        try {
                            new java.io.PrintWriter("data/users.txt").close();
                            new java.io.PrintWriter("data/products.txt").close();
                            new java.io.PrintWriter("data/orders.txt").close();
                            io.printMessage("All data deleted.");
                        } catch (Exception e) {
                            io.printError("Error deleting data.");
                        }
                    }
                    break;
                    
                case 8:
                    io.printMessage("Logging out of Admin Menu.");
                    adminRunning = false;
                    break;
                    
                default:
                    io.printError("Invalid choice.");
            }
        }
    }

    // --- CUSTOMER MENU LOGIC ---
    private static void runCustomerMenu(IOInterface io, User customer, ProductOperation productOp) {
        boolean customerRunning = true;
        
        while (customerRunning) {
            int choice = io.displayCustomerMenu();
            
            switch (choice) {
                case 1: // Browse products
                    int page = 1;
                    boolean viewingProducts = true;
                    while (viewingProducts) {
                        ProductOperation.ProductListResult result = productOp.getProductList(page);
                        io.printMessage("\n===== Product List (Page " + result.currentPage + "/" + result.totalPages + ") =====");
                        
                        if (result.list.isEmpty()) {
                            io.printMessage("No products found.");
                        } else {
                            for (Product p : result.list) {
                                io.printMessage(p.toString());
                            }
                        }
                        
                        String nav = io.getStringInput("Enter 'n' for next, 'p' for previous, or 'b' to go back: ");
                        if (nav.equalsIgnoreCase("n") && page < result.totalPages) page++;
                        else if (nav.equalsIgnoreCase("p") && page > 1) page--;
                        else if (nav.equalsIgnoreCase("b")) viewingProducts = false;
                    }
                    break;
                    
                case 2:
                    io.printMessage("Showing order history... (Requires OrderOperation).");
                    break;
                    
                case 3:
                    io.printMessage("Buying product... (Requires OrderOperation).");
                    break;
                    
                case 4:
                    io.printMessage("Logging out.");
                    customerRunning = false;
                    break;
                    
                default:
                    io.printError("Invalid choice.");
            }
        }
    }
}