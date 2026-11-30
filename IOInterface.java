import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class IOInterface {

    public static final int PAGE_SIZE = 10;

    private static IOInterface instance;

    private final Scanner scanner = new Scanner(System.in);

    private IOInterface() {
    }

    public static IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    public String getUserInput(String prompt) {
        System.out.print(prompt);
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
            return ""; 
        }
    }

    public String getValidInput(String prompt, Predicate<String> validator, String errorMessage) {
        while (true) {
            String input = getUserInput(prompt).trim();
            if (input.equalsIgnoreCase("b")) {
                return null;
            }
            if (validator.test(input)) {
                return input;
            }
            printErrorMessage(errorMessage);
        }
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printErrorMessage(String message) {
        System.out.println("Error: " + message);
    }

    public void mainMenu() {
        System.out.println();
        System.out.println("====== E-Commerce System ======");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Quit");
        System.out.println("===============================");
    }

    public void adminMenu() {
        System.out.println();
        System.out.println("====== Admin Menu ======");
        System.out.println("1. Show products");
        System.out.println("2. Add customers");
        System.out.println("3. Show customers");
        System.out.println("4. Show orders");
        System.out.println("5. Generate test data");
        System.out.println("6. Generate all statistical figures");
        System.out.println("7. Delete all data");
        System.out.println("8. Logout");
        System.out.println("========================");
    }

    public void customerMenu() {
        System.out.println();
        System.out.println("====== Customer Menu ======");
        System.out.println("1. Show profile");
        System.out.println("2. Update profile");
        System.out.println("3. Show products");
        System.out.println("4. Show history orders");
        System.out.println("5. Generate consumption figures");
        System.out.println("6. Logout");
        System.out.println("===========================");
    }

    public <T> void browse(String title, List<T> items, String idLabel, Consumer<String> onOtherInput) {
        browse(title, items, idLabel, "view details", onOtherInput);
    }
    public <T> void browse(String title, List<T> items, String idLabel,String idAction, Consumer<String> onOtherInput) {
        int page = 1;
        while (true) {
            PageResult<T> result = PageResult.of(items, page, PAGE_SIZE);
            page = result.getPageNumber();
            showPage(title, result);

            String hint = (idLabel == null)
                    ? "Enter 'n' for next page, 'p' for previous page, or 'b' to go back"
                    : "Enter 'n' for next page, 'p' for previous page, 'b' to go back, or a " + idLabel + " to " + idAction;
            System.out.println();
            System.out.println("Page " + page + " of " + result.getTotalPages());
            System.out.println(hint);
            String input = getUserInput("Enter your choice: ").trim();

            if (input.equalsIgnoreCase("n")) {
                if (page < result.getTotalPages()) {
                    page++;
                } else {
                    printMessage("You are already on the last page.");
                }
            } else if (input.equalsIgnoreCase("p")) {
                if (page > 1) {
                    page--;
                } else {
                    printMessage("You are already on the first page.");
                }
            } else if (input.equalsIgnoreCase("b")) {
                return;
            } else if (onOtherInput != null && !input.isEmpty()) {
                onOtherInput.accept(input);
            } else {
                printErrorMessage("Invalid choice.");
            }
        }
    }

    private <T> void showPage(String title, PageResult<T> page) {
        System.out.println();
        System.out.println("====== " + title + " (Page " + page.getPageNumber() + "/" + page.getTotalPages() + ") ======");
        if (page.getItems().isEmpty()) {
            System.out.println("(no records)");
            return;
        }
        int number = page.getStartIndex() + 1;
        for (T item : page.getItems()) {
            System.out.println(number++ + ". " + item);
        }
    }
}
