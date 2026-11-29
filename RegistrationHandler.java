
public final class RegistrationHandler {

    private RegistrationHandler() {
    }

    public static void registerCustomer() {
        IOInterface io = IOInterface.getInstance();
        UserOperation ops = UserOperation.getInstance();

        io.printMessage("\n====== Register ======  (type 'b' at any prompt to cancel)");

        String name = io.getValidInput("Enter username (letters and underscores, at least 5 characters): ",
                s -> ops.validateUsername(s) && !ops.checkUsernameExist(s),
                "Username must have at least 5 letters/underscores and must not be taken.");
        if (name == null) {
            return;
        }
        String password = io.getValidInput("Enter password (at least 5 characters, with a letter and a digit): ",
                ops::validatePassword,
                "Password must have at least 5 characters, with at least one letter and one digit, and no spaces.");
        if (password == null) {
            return;
        }
        String email = io.getValidInput("Enter email: ", ops::validateEmail,
                "Email must look like name@example.com.");
        if (email == null) {
            return;
        }
        String mobile = io.getValidInput("Enter mobile (10 digits, starting with 03 or 04): ", ops::validateMobile,
                "Mobile must be 10 digits and start with 03 or 04.");
        if (mobile == null) {
            return;
        }

        if (ops.registerUser(name, password, email, mobile)) {
            io.printMessage("Registration successful. You can now log in as '" + name + "'.");
        } else {
            io.printErrorMessage("Registration failed.");
        }
    }
}
