import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * Business logic for users: loading/saving, login, registration, validation and
 * password encryption. This is a singleton so that the whole program shares one user list.
 */
public class UserOperation {

    private static UserOperation instance;

    private static final String CHARS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String PREFIX = "^^";
    private static final String SUFFIX = "$$";

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z_]{5,}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)\\S{5,}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern MOBILE = Pattern.compile("^0[34]\\d{8}$");

    private final ArrayList<User> users = new ArrayList<>();

    private UserOperation() {
        loadUsers();
    }

    /**
     * Returns the single shared instance.
     *
     * @return the instance
     */
    public static UserOperation getInstance() {
        if (instance == null) {
            instance = new UserOperation();
        }
        return instance;
    }

    // ------------------------------------------------------------------ file I/O

    /** Reads user.txt. If the file has no users, a default admin (admin / admin123) is created. */
    private void loadUsers() {
        users.clear();
        for (String line : FileManager.readLines(FileManager.USER_FILE)) {
            Map<String, String> f = FileManager.parseLine(line);
            if (!f.containsKey("user_id") || !f.containsKey("user_name")) {
                continue; // skip malformed line
            }
            String role = f.getOrDefault("user_role", "customer");
            if ("admin".equals(role)) {
                users.add(new Admin(f.get("user_id"), f.get("user_name"), f.getOrDefault("user_password", ""),
                        f.getOrDefault("user_register_time", ""), role));
            } else {
                users.add(new Customer(f.get("user_id"), f.get("user_name"), f.getOrDefault("user_password", ""),
                        f.getOrDefault("user_register_time", ""), role,
                        f.getOrDefault("user_email", ""), f.getOrDefault("user_mobile", "")));
            }
        }
        if (users.isEmpty()) {
            users.add(new Admin(generateUserId(), "admin", encryptPassword("admin123"), TimeUtil.now(), "admin"));
            saveUsers();
        }
    }

    /** Writes the whole user list back to user.txt. */
    public void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(u.toString());
        }
        FileManager.writeLines(FileManager.USER_FILE, lines);
    }

    // ------------------------------------------------------------------ passwords and ids

    private char randomChar() {
        return CHARS.charAt(ThreadLocalRandom.current().nextInt(CHARS.length()));
    }

    /**
     * Encrypts a password. Every original character is hidden behind two random characters
     * and the result is wrapped in {@code ^^ ... $$}. For example {@code "ab1"} could become
     * {@code ^^x9aQ2bK71$$}. (Rule inferred from the sample passwords in the demo screenshots.)
     *
     * @param plain the password typed by the user
     * @return the encrypted password
     */
    public String encryptPassword(String plain) {
        StringBuilder sb = new StringBuilder(PREFIX);
        for (char c : plain.toCharArray()) {
            sb.append(randomChar()).append(randomChar()).append(c);
        }
        return sb.append(SUFFIX).toString();
    }

    /**
     * Reverses {@link #encryptPassword(String)} by keeping every third character.
     *
     * @param encrypted a string produced by {@code encryptPassword}
     * @return the original password, or {@code null} if the text is not a valid encrypted password
     */
    public String decryptPassword(String encrypted) {
        if (encrypted == null || !encrypted.startsWith(PREFIX) || !encrypted.endsWith(SUFFIX)
                || encrypted.length() < PREFIX.length() + SUFFIX.length() + 3) {
            return null;
        }
        String body = encrypted.substring(PREFIX.length(), encrypted.length() - SUFFIX.length());
        if (body.length() % 3 != 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 2; i < body.length(); i += 3) {
            sb.append(body.charAt(i));
        }
        return sb.toString();
    }

    /**
     * Generates a user id that is not used yet: {@code u_} followed by 10 digits.
     *
     * @return a new unique user id
     */
    public String generateUserId() {
        String id;
        do {
            id = "u_" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        } while (findById(id) != null);
        return id;
    }

    // ------------------------------------------------------------------ validation

    /**
     * Username rule: at least 5 characters, only letters and underscores.
     *
     * @param userName text to check
     * @return true if valid
     */
    public boolean validateUsername(String userName) {
        return userName != null && USERNAME.matcher(userName).matches();
    }

    /**
     * Password rule: at least 5 characters, no spaces, at least one letter and one digit.
     *
     * @param password text to check
     * @return true if valid
     */
    public boolean validatePassword(String password) {
        return password != null && PASSWORD.matcher(password).matches();
    }

    /**
     * Email rule: a normal {@code name@domain.tld} address.
     *
     * @param email text to check
     * @return true if valid
     */
    public boolean validateEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    /**
     * Mobile rule: exactly 10 digits, starting with 03 or 04.
     *
     * @param mobile text to check
     * @return true if valid
     */
    public boolean validateMobile(String mobile) {
        return mobile != null && MOBILE.matcher(mobile).matches();
    }

    // ------------------------------------------------------------------ lookup

    /**
     * Checks whether a username is already taken.
     *
     * @param userName the username
     * @return true if a user with this name exists
     */
    public boolean checkUsernameExist(String userName) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds a user by id.
     *
     * @param userId the id
     * @return the user, or {@code null}
     */
    public User findById(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Finds a user by username.
     *
     * @param userName the username
     * @return the user, or {@code null}
     */
    public User findByUserName(String userName) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Finds a customer by id (admins are ignored).
     *
     * @param userId the id
     * @return the customer, or {@code null}
     */
    public Customer findCustomerById(String userId) {
        User u = findById(userId);
        return (u instanceof Customer) ? (Customer) u : null;
    }

    /**
     * Returns all customers (not admins) in file order.
     *
     * @return a new list of customers
     */
    public ArrayList<Customer> getCustomers() {
        ArrayList<Customer> list = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Customer) {
                list.add((Customer) u);
            }
        }
        return list;
    }

    // ------------------------------------------------------------------ login / register

    /**
     * Checks a username and password.
     *
     * @param userName  the username
     * @param userPassword the plain password typed by the user
     * @return the matching {@link Admin} or {@link Customer}, or {@code null} if login fails
     */
    public User login(String userName, String userPassword) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                String real = decryptPassword(u.getUserPassword());
                return (real != null && real.equals(userPassword)) ? u : null;
            }
        }
        return null;
    }

    /**
     * Registers a new customer with the current time as register time.
     *
     * @param userName     username
     * @param userPassword plain password (it is encrypted before saving)
     * @param userEmail    email
     * @param userMobile   mobile number
     * @return true if the customer was created, false if any field is invalid or the username exists
     */
    public boolean registerUser(String userName, String userPassword, String userEmail, String userMobile) {
        return registerUser(userName, userPassword, userEmail, userMobile, TimeUtil.now());
    }

    /**
     * Registers a new customer with a given register time (used by the test-data generator).
     *
     * @param userName     username
     * @param userPassword plain password
     * @param userEmail    email
     * @param userMobile   mobile number
     * @param registerTime register time in {@code dd-MM-yyyy_HH:mm:ss}
     * @return true if the customer was created
     */
    public boolean registerUser(String userName, String userPassword, String userEmail,
                                String userMobile, String registerTime) {
        if (!validateUsername(userName) || !validatePassword(userPassword) || !validateEmail(userEmail)
                || !validateMobile(userMobile) || checkUsernameExist(userName)) {
            return false;
        }
        users.add(new Customer(generateUserId(), userName, encryptPassword(userPassword),
                registerTime, "customer", userEmail, userMobile));
        saveUsers();
        return true;
    }

    // ------------------------------------------------------------------ update profile

    /**
     * Changes a customer's username (must be valid and unused).
     *
     * @param c       the customer
     * @param newName new username
     * @return true if changed
     */
    public boolean updateUserName(Customer c, String newName) {
        if (!validateUsername(newName) || checkUsernameExist(newName)) {
            return false;
        }
        c.setUserName(newName);
        saveUsers();
        return true;
    }

    /**
     * Changes a customer's password.
     *
     * @param c           the customer
     * @param newPassword new plain password
     * @return true if changed
     */
    public boolean updatePassword(Customer c, String newPassword) {
        if (!validatePassword(newPassword)) {
            return false;
        }
        c.setUserPassword(encryptPassword(newPassword));
        saveUsers();
        return true;
    }

    /**
     * Changes a customer's email.
     *
     * @param c        the customer
     * @param newEmail new email
     * @return true if changed
     */
    public boolean updateEmail(Customer c, String newEmail) {
        if (!validateEmail(newEmail)) {
            return false;
        }
        c.setUserEmail(newEmail);
        saveUsers();
        return true;
    }

    /**
     * Changes a customer's mobile number.
     *
     * @param c         the customer
     * @param newMobile new mobile number
     * @return true if changed
     */
    public boolean updateMobile(Customer c, String newMobile) {
        if (!validateMobile(newMobile)) {
            return false;
        }
        c.setUserMobile(newMobile);
        saveUsers();
        return true;
    }

    // ------------------------------------------------------------------ delete

    /**
     * Deletes every customer. Admin accounts are kept so that someone can still log in.
     *
     * @return how many customers were removed
     */
    public int deleteAllCustomers() {
        int before = users.size();
        users.removeIf(u -> u instanceof Customer);
        saveUsers();
        return before - users.size();
    }
}
