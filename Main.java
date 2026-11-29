/**
 * Entry point of the E-Commerce console program. Shows the main menu
 * (Login / Register / Quit) and hands over to the admin or customer menu after a login.
 */
public class Main {

    /**
     * Starts the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        IOInterface io = IOInterface.getInstance();
        boolean running = true;
        while (running) {
            io.mainMenu();
            String choice = io.getUserInput("Enter your choice: ").trim();
            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    RegistrationHandler.registerCustomer();
                    break;
                case "3":
                    io.printMessage("Goodbye!");
                    running = false;
                    break;
                default:
                    io.printErrorMessage("Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    /** Asks for "username password" on one line and opens the menu that matches the user's role. */
    private static void login() {
        IOInterface io = IOInterface.getInstance();
        String line = io.getUserInput("Enter username and password: ").trim();
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            io.printErrorMessage("Please type the username and the password separated by a space.");
            return;
        }

        User user = UserOperation.getInstance().login(parts[0], parts[1]);
        if (user == null) {
            io.printErrorMessage("Invalid username or password.");
        } else if (user instanceof Admin) {
            io.printMessage("\nLogin successful. Welcome, " + user.getUserName() + "!");
            new AdminMenu().run();
        } else {
            io.printMessage("\nLogin successful. Welcome, " + user.getUserName() + "!");
            new CustomerMenu((Customer) user).run();
        }
    }
}
