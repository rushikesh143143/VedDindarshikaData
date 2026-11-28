import java.io.File;
import java.io.FileInputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class InspectImage {
    public static void main(String[] args) {
        String art = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";
        String[] testFiles = {
            "detail_chaturthi_ganesha.png",
            "detail_pournima_golden_moon.png",
            "home_grid_new_icons.png",
            "fixed_detail_ekadashi.png",
            "fixed_detail_amavasya.png",
            "real_app_home_calendar.png",
            "real_app_rashi_bhavishya.png",
            "real_app_chaturthi_timings.png",
            "real_app_screen_2397.png"
        };

        for (String tf : testFiles) {
            File f = new File(art + tf);
            if (!f.exists()) {
                System.out.println(tf + " DOES NOT EXIST");
                continue;
            }
            try {
                FileInputStream fis = new FileInputStream(f);
                byte[] header = new byte[16];
                int read = fis.read(header);
                fis.close();

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < read; i++) {
                    sb.append(String.format("%02X ", header[i]));
                }

                BufferedImage img = ImageIO.read(f);
                if (img != null) {
                    System.out.println(tf + " -> OK: " + img.getWidth() + "x" + img.getHeight() + " | Header: " + sb.toString());
                } else {
                    System.out.println(tf + " -> NULL | Header: " + sb.toString());
                }
            } catch (Exception e) {
                System.out.println(tf + " -> ERROR: " + e.getMessage());
            }
        }
    }
}
