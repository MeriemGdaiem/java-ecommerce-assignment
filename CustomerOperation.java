/**
 * Handles customer stuff like checking if their email is valid and saving them to the file.
 */
public class CustomerOperation {
    private static CustomerOperation instance;

    private CustomerOperation() {
    }

    public static CustomerOperation getInstance() {
        if (instance == null) {
            instance = new CustomerOperation();
        }
        return instance;
    }

    /**
     * Checks if the email looks right (has an @ and a dot).
     * @param email The email to check
     * @return true if it's valid
     */
    public boolean validateEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Checks if mobile is 10 digits and starts with 04 or 03.
     * @param mobile The mobile number to check
     * @return true if it's valid
     */
    public boolean validateMobile(String mobile) {
        return mobile != null && mobile.matches("^(04|03)\\d{8}$");
    }

    /**
     * Registers a new customer and saves them into data/users.txt.
     */
    public boolean registerCustomer(String userName, String userPassword, String userEmail, String userMobile) {
        UserOperation userOp = UserOperation.getInstance();

        // Run all the validation checks first before saving
        if (!userOp.validateUsername(userName)) return false;
        if (!userOp.validatePassword(userPassword)) return false;
        if (!validateEmail(userEmail)) return false;
        if (!validateMobile(userMobile)) return false;
        if (userOp.checkUsernameExist(userName)) return false;

        // Make their ID and get the current time
        String userId = userOp.generateUniqueUserId();
        String regTime = new java.text.SimpleDateFormat("dd-MM-yyyy_HH:mm:ss").format(new java.util.Date());
        
        // Encrypt the password before saving
        String encryptedPass = userOp.encryptPassword(userPassword);

        // Create the object
        Customer newCustomer = new Customer(userId, userName, encryptedPass, regTime, "customer", userEmail, userMobile);

        // Save it to the file
        try {
            java.io.FileWriter fw = new java.io.FileWriter("data/users.txt", true);
            java.io.PrintWriter pw = new java.io.PrintWriter(fw);
            pw.println(newCustomer.toString());
            pw.close();
            return true;
        } catch (Exception e) {
            System.out.println("Error registering customer: " + e.getMessage());
            return false;
        }
    }
}