import java.io.File;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class InspectStepsMedia {
    public static void main(String[] args) {
        String base = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\steps\\";
        String[] steps = {
            "12650", "12662", "12676", "12336", "12159", "12135", "3761", "3415", "3407", "3115", "3111", "3107", "3071", "3045", "2858", "2850", "2842", "2718", "2566", "2477", "2397", "2217"
        };
        for (String s : steps) {
            File f = new File(base + s + "\\media_0.png");
            if (f.exists()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        System.out.println("Step " + s + ": OK " + img.getWidth() + "x" + img.getHeight() + " (" + f.length() + " bytes)");
                    } else {
                        System.out.println("Step " + s + ": ImageIO returned null");
                    }
                } catch (Exception e) {
                    System.out.println("Step " + s + ": ERR " + e.getMessage());
                }
            }
        }
    }
}
