/**
 * Handles admin specific tasks, like creating the default admin account.
 */
public class AdminOperation {
    private static AdminOperation instance;

    private AdminOperation() {
    }

    public static AdminOperation getInstance() {
        if (instance == null) {
            instance = new AdminOperation();
        }
        return instance;
    }

    /**
     * Creates the default admin account if it doesn't exist yet.
     * This runs when the system starts.
     */
    public void registerAdmin() {
        UserOperation userOp = UserOperation.getInstance();
        
        
        if (userOp.checkUsernameExist("admin")) {
            return; 
        }

       
        String userId = userOp.generateUniqueUserId();
        String regTime = new java.text.SimpleDateFormat("dd-MM-yyyy_HH:mm:ss").format(new java.util.Date());
        String encryptedPass = userOp.encryptPassword("admin123");
        
        Admin admin = new Admin(userId, "admin", encryptedPass, regTime, "admin");


        try {
            java.io.FileWriter fw = new java.io.FileWriter("data/users.txt", true);
            java.io.PrintWriter pw = new java.io.PrintWriter(fw);
            pw.println(admin.toString());
            pw.close();
        } catch (Exception e) {
            System.out.println("Error registering admin: " + e.getMessage());
        }
    }
}