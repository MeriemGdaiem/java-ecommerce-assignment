import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FileManager {
    public static final String DATA_DIR = "data";
    public static final String USER_FILE = DATA_DIR + "/user.txt";
    public static final String PRODUCT_FILE = DATA_DIR + "/product.txt";
    public static final String ORDER_FILE = DATA_DIR + "/order.txt";
    private static final Pattern FIELD =
            Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"([^\"]*)\"|([-+0-9.eE]+))");

    private FileManager() {
    }
    
    public static List<String> readLines(String path) {
        Path file = Paths.get(path);
        List<String> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()) {
                    result.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Error: cannot read " + path + " (" + e.getMessage() + ")");
        }
        return result;
    }

    public static void writeLines(String path, List<String> lines) {
        Path file = Paths.get(path);
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Error: cannot write " + path + " (" + e.getMessage() + ")");
        }
    }
    public static Map<String, String> parseLine(String line) {
        Map<String, String> map = new HashMap<>();
        Matcher m = FIELD.matcher(line);
        while (m.find()) {
            map.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3));
        }
        return map;
    }
}
