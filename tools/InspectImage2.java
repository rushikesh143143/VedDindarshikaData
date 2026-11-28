import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class InspectImage2 {
    public static void main(String[] args) {
        String art = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";
        String[] files = {
            "real_app_screen_2850.png",
            "real_app_screen_2842.png",
            "real_app_screen_2566.png",
            "real_app_calendar_pages_sync.png",
            "real_app_calendar_no_ads.png"
        };
        for (String f : files) {
            try {
                BufferedImage img = ImageIO.read(new File(art + f));
                System.out.println(f + " -> " + (img != null ? (img.getWidth() + "x" + img.getHeight()) : "NULL"));
            } catch (Exception e) {
                System.out.println(f + " -> ERR: " + e.getMessage());
            }
        }
    }
}
