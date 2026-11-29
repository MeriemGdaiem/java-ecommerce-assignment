import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * All keyboard input and screen output of the program goes through this singleton,
 * so the menus and operations never touch {@code System.in} directly.
 */
public class IOInterface {

    /** Number of items shown on one page of a list. */
    public static final int PAGE_SIZE = 10;

    private static IOInterface instance;

    private final Scanner scanner = new Scanner(System.in);

    private IOInterface() {
    }

    /**
     * Returns the single shared instance.
     *
     * @return the instance
     */
    public static IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    // ------------------------------------------------------------------ basic input / output

    /**
     * Prints a prompt (without a new line) and reads one line. If the input stream is closed
     * (for example Ctrl+D) the program ends.
     *
     * @param prompt text shown before the cursor
     * @return the line typed by the user, without the line break
     */
    public String getUserInput(String prompt) {
        System.out.print(prompt);
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
            return ""; // never reached
        }
    }

    /**
     * Asks until the input passes a check. Typing {@code b} cancels.
     *
     * @param prompt       text shown before the cursor
     * @param validator    returns true for acceptable input
     * @param errorMessage text shown when the input is rejected
     * @return the accepted input, or {@code null} if the user cancelled
     */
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

    /**
     * Prints a line of text.
     *
     * @param message the text
     */
    public void printMessage(String message) {
        System.out.println(message);
    }

    /**
     * Prints an error line.
     *
     * @param message what went wrong
     */
    public void printErrorMessage(String message) {
        System.out.println("Error: " + message);
    }

    // ------------------------------------------------------------------ menus

    /** Shows the main menu. */
    public void mainMenu() {
        System.out.println();
        System.out.println("====== E-Commerce System ======");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Quit");
        System.out.println("===============================");
    }

    /** Shows the admin menu. */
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

    /** Shows the customer menu. */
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

    // ------------------------------------------------------------------ paged lists

    /**
     * Shows a list page by page. The user types {@code n} (next), {@code p} (previous) or {@code b} (back).
     * If {@code idLabel} is given, any other input is passed to {@code onOtherInput} (for example a customer ID).
     *
     * @param title        name of the list, e.g. "Product List"
     * @param items        the full list
     * @param idLabel      what the user may type besides n/p/b (e.g. "customer ID"), or {@code null} for nothing
     * @param onOtherInput called with the typed text when it is not n, p or b; may be {@code null}
     * @param <T>          item type
     */
    public <T> void browse(String title, List<T> items, String idLabel, Consumer<String> onOtherInput) {
        int page = 1;
        while (true) {
            PageResult<T> result = PageResult.of(items, page, PAGE_SIZE);
            page = result.getPageNumber();
            showPage(title, result);

            String hint = (idLabel == null)
                    ? "Enter 'n' for next page, 'p' for previous page, or 'b' to go back"
                    : "Enter 'n' for next page, 'p' for previous page, 'b' to go back, or a " + idLabel + " to view details";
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
