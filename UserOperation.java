import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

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

    public static UserOperation getInstance() {
        if (instance == null) {
            instance = new UserOperation();
        }
        return instance;
    }
    private void loadUsers() {
        users.clear();
        for (String line : FileManager.readLines(FileManager.USER_FILE)) {
            Map<String, String> f = FileManager.parseLine(line);
            if (!f.containsKey("user_id") || !f.containsKey("user_name")) {
                continue;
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
    public void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(u.toString());
        }
        FileManager.writeLines(FileManager.USER_FILE, lines);
    }

    private char randomChar() {
        return CHARS.charAt(ThreadLocalRandom.current().nextInt(CHARS.length()));
    }
    public String encryptPassword(String plain) {
        StringBuilder sb = new StringBuilder(PREFIX);
        for (char c : plain.toCharArray()) {
            sb.append(randomChar()).append(randomChar()).append(c);
        }
        return sb.append(SUFFIX).toString();
    }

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

    public String generateUserId() {
        String id;
        do {
            id = "u_" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        } while (findById(id) != null);
        return id;
    }
    public boolean validateUsername(String userName) {
        return userName != null && USERNAME.matcher(userName).matches();
    }
    public boolean validatePassword(String password) {
        return password != null && PASSWORD.matcher(password).matches();
    }
    public boolean validateEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }
    public boolean validateMobile(String mobile) {
        return mobile != null && MOBILE.matcher(mobile).matches();
    }

    public boolean checkUsernameExist(String userName) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                return true;
            }
        }
        return false;
    }
    public User findById(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }
    public User findByUserName(String userName) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                return u;
            }
        }
        return null;
    }
    public Customer findCustomerById(String userId) {
        User u = findById(userId);
        return (u instanceof Customer) ? (Customer) u : null;
    }

    public ArrayList<Customer> getCustomers() {
        ArrayList<Customer> list = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Customer) {
                list.add((Customer) u);
            }
        }
        return list;
    }

    public User login(String userName, String userPassword) {
        for (User u : users) {
            if (u.getUserName().equals(userName)) {
                String real = decryptPassword(u.getUserPassword());
                return (real != null && real.equals(userPassword)) ? u : null;
            }
        }
        return null;
    }

    public boolean registerUser(String userName, String userPassword, String userEmail, String userMobile) {
        return registerUser(userName, userPassword, userEmail, userMobile, TimeUtil.now());
    }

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

    public boolean updateUserName(Customer c, String newName) {
        if (!validateUsername(newName) || checkUsernameExist(newName)) {
            return false;
        }
        c.setUserName(newName);
        saveUsers();
        return true;
    }

    public boolean updatePassword(Customer c, String newPassword) {
        if (!validatePassword(newPassword)) {
            return false;
        }
        c.setUserPassword(encryptPassword(newPassword));
        saveUsers();
        return true;
    }
    public boolean updateEmail(Customer c, String newEmail) {
        if (!validateEmail(newEmail)) {
            return false;
        }
        c.setUserEmail(newEmail);
        saveUsers();
        return true;
    }

    public boolean updateMobile(Customer c, String newMobile) {
        if (!validateMobile(newMobile)) {
            return false;
        }
        c.setUserMobile(newMobile);
        saveUsers();
        return true;
    }

    public int deleteAllCustomers() {
        int before = users.size();
        users.removeIf(u -> u instanceof Customer);
        saveUsers();
        return before - users.size();
    }
        public String generateUniqueUserId() {
        java.util.Random rand = new java.util.Random();
        long number = 1000000000L + (long)(rand.nextDouble() * 9000000000L);
        return "u_" + number;
    }
}
