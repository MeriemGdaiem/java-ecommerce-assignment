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

/**
 * Low-level helper for the plain-text data files. Every line of a data file is one flat
 * JSON object, for example {@code {"order_id":"o_00001","user_id":"u_0000000002",...}}.
 * No external JSON library is needed: the small parser below is enough for flat objects.
 */
public final class FileManager {

    /** Folder that holds the data files (relative to the folder the program is started from). */
    public static final String DATA_DIR = "data";
    /** Path of the user file. */
    public static final String USER_FILE = DATA_DIR + "/user.txt";
    /** Path of the product file. */
    public static final String PRODUCT_FILE = DATA_DIR + "/product.txt";
    /** Path of the order file. */
    public static final String ORDER_FILE = DATA_DIR + "/order.txt";

    /** Matches {@code "key":"text"} and {@code "key":123.4}; works with or without spaces. */
    private static final Pattern FIELD =
            Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"([^\"]*)\"|([-+0-9.eE]+))");

    private FileManager() {
    }

    /**
     * Reads all non-blank lines of a file. A missing file is treated as empty.
     *
     * @param path path of the file
     * @return the lines, never {@code null}
     */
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

    /**
     * Overwrites a file with the given lines, creating the folder if needed.
     *
     * @param path  path of the file
     * @param lines the lines to write
     */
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

    /**
     * Parses one flat JSON line into a key/value map. Numbers are returned as text.
     *
     * @param line one line of a data file
     * @return map from field name to value
     */
    public static Map<String, String> parseLine(String line) {
        Map<String, String> map = new HashMap<>();
        Matcher m = FIELD.matcher(line);
        while (m.find()) {
            map.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3));
        }
        return map;
    }
}
