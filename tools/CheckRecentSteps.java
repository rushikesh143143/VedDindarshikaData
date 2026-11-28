import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class CheckRecentSteps {
    public static void main(String[] args) throws Exception {
        String base = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\steps\\";
        String[] steps = {"12757", "12766"};
        for (String s : steps) {
            File f = new File(base + s + "\\media_0.png");
            if (f.exists()) {
                BufferedImage img = ImageIO.read(f);
                System.out.println("Step " + s + ": " + (img != null ? (img.getWidth() + "x" + img.getHeight()) : "null") + " (" + f.length() + " bytes)");
            } else {
                System.out.println("Step " + s + ": not found");
            }
        }
    }
}
