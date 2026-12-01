import java.util.Scanner;

/**
 * This class handles all the console printing and reading user input.
 * No other class should use System.out or Scanner.
 */
public class IOInterface {
    private static IOInterface instance;
    private Scanner scanner;

    private IOInterface() {
        scanner = new Scanner(System.in);
    }

    public static IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    /**
     * Reads a text input from the user.
     */
    public String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads a number input from the user. Keeps asking if they type letters.
     */
    public int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int input = Integer.parseInt(scanner.nextLine().trim());
                return input;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Shows the main menu and gets the choice.
     */
    public int displayMainMenu() {
        System.out.println("\n===== E-Commerce System =====");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Quit");
        System.out.println("=============================");
        return getIntInput("Enter your choice: ");
    }

    /**
     * Shows the admin menu.
     */
    public int displayAdminMenu() {
        System.out.println("\n===== Admin Menu =====");
        System.out.println("1. Show products");
        System.out.println("2. Add customers");
        System.out.println("3. Show customers");
        System.out.println("4. Show orders");
        System.out.println("5. Generate test data");
        System.out.println("6. Generate all statistical figures");
        System.out.println("7. Delete all data");
        System.out.println("8. Logout");
        System.out.println("======================");
        return getIntInput("Enter your choice: ");
    }

    /**
     * Shows the customer menu.
     */
    public int displayCustomerMenu() {
        System.out.println("\n===== Customer Menu =====");
        System.out.println("1. Show products");
        System.out.println("2. Show order history");
        System.out.println("3. Buy product");
        System.out.println("4. Logout");
        System.out.println("=========================");
        return getIntInput("Enter your choice: ");
    }

    // Helper methods to print messages
    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printError(String error) {
        System.out.println("ERROR: " + error);
    }
}