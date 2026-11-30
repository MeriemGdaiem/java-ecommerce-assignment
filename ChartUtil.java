import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public final class ChartUtil {

    private static final Color[] PALETTE = {
        new Color(0x2E86AB), new Color(0xE07A5F), new Color(0x3D9970), new Color(0xF2CC8F),
        new Color(0x8E6C8A), new Color(0x6C757D), new Color(0xD1495B), new Color(0x00A6A6)
    };

    static {
        System.setProperty("java.awt.headless", "true"); 
    }

    private ChartUtil() {
    }

    public static void showBarChart(String title, Map<String, Double> data, String fileName) {
        printBarChart(title, data);
        saveBarChart(title, data, fileName);
    }

    public static void showPieChart(String title, Map<String, Double> data, String fileName) {
        printPieChart(title, data);
        savePieChart(title, data, fileName);
    }

    private static void printBarChart(String title, Map<String, Double> data) {
        System.out.println("\n--- " + title + " ---");
        if (data.isEmpty()) {
            System.out.println("(no data)");
            return;
        }
        double max = maxValue(data);
        int labelWidth = 1;
        for (String label : data.keySet()) {
            labelWidth = Math.max(labelWidth, Math.min(30, label.length()));
        }
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int bars = (int) Math.round(e.getValue() / max * 40);
            System.out.printf("%-" + labelWidth + "s | %s %s%n",
                    truncate(e.getKey(), 30), "#".repeat(bars), formatValue(e.getValue()));
        }
    }

    private static void printPieChart(String title, Map<String, Double> data) {
        System.out.println("\n--- " + title + " ---");
        double total = total(data);
        if (data.isEmpty() || total <= 0) {
            System.out.println("(no data)");
            return;
        }
        for (Map.Entry<String, Double> e : data.entrySet()) {
            System.out.printf("%-30s %s (%.1f%%)%n", truncate(e.getKey(), 30),
                    formatValue(e.getValue()), e.getValue() / total * 100);
        }
    }



    private static void saveBarChart(String title, Map<String, Double> data, String path) {
        if (data.isEmpty()) {
            return;
        }
        int left = 240;
        int right = 100;
        int top = 60;
        int rowHeight = 30;
        int width = 900;
        int height = top + data.size() * rowHeight + 30;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        try {
            Graphics2D g = image.createGraphics();
            try {
                prepare(g, width, height);
                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
                g.drawString(title, 20, 35);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

                double max = maxValue(data);
                int y = top;
                int i = 0;
                for (Map.Entry<String, Double> e : data.entrySet()) {
                    int barLength = (int) Math.round(e.getValue() / max * (width - left - right));
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(truncate(e.getKey(), 34), 20, y + 18);
                    g.setColor(PALETTE[i % PALETTE.length]);
                    g.fillRect(left, y + 4, Math.max(barLength, 1), rowHeight - 10);
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(formatValue(e.getValue()), left + barLength + 6, y + 18);
                    y += rowHeight;
                    i++;
                }
            } finally {
                g.dispose();
            }
            write(image, path);
        } catch (Exception | Error e) {
            System.out.println("(Could not save image: " + e + ")");
        }
    }

    private static void savePieChart(String title, Map<String, Double> data, String path) {
        double total = total(data);
        if (data.isEmpty() || total <= 0) {
            return;
        }
        int width = 820;
        int height = 460;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        try {
            Graphics2D g = image.createGraphics();
            try {
                prepare(g, width, height);
                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
                g.drawString(title, 20, 35);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

                double start = 90;
                int i = 0;
                int legendY = 90;
                for (Map.Entry<String, Double> e : data.entrySet()) {
                    double extent = -e.getValue() / total * 360; // negative = clockwise
                    g.setColor(PALETTE[i % PALETTE.length]);
                    g.fill(new Arc2D.Double(30, 70, 340, 340, start, extent, Arc2D.PIE));
                    g.fillRect(420, legendY - 12, 14, 14);
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(String.format("%s: %s (%.1f%%)", truncate(e.getKey(), 30),
                            formatValue(e.getValue()), e.getValue() / total * 100), 442, legendY);
                    start += extent;
                    legendY += 28;
                    i++;
                }
            } finally {
                g.dispose();
            }
            write(image, path);
        } catch (Exception | Error e) {
            System.out.println("(Could not save image: " + e + ")");
        }
    }
    private static void prepare(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
    }

    private static void write(BufferedImage image, String path) throws IOException {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        javax.imageio.ImageIO.write(image, "png", file);
        System.out.println("Saved: " + path);
    }

    private static double maxValue(Map<String, Double> data) {
        double max = 0;
        for (double v : data.values()) {
            max = Math.max(max, v);
        }
        return max <= 0 ? 1 : max;
    }

    private static double total(Map<String, Double> data) {
        double sum = 0;
        for (double v : data.values()) {
            sum += v;
        }
        return sum;
    }

    private static String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private static String formatValue(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format("%.2f", value);
    }
}
