import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class InspectScreens {
    public static void main(String[] args) throws Exception {
        String base = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\steps\\";
        String art = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";

        String[][] map = {
            {"12650", "real_app_home_calendar.png"},
            {"12662", "real_app_rashi_bhavishya.png"},
            {"12676", "real_app_chaturthi_timings.png"},
            {"12336", "real_app_calendar_pages_sync.png"},
            {"12159", "real_app_calendar_no_ads.png"},
            {"2850", "real_app_screen_2850.png"},
            {"2842", "real_app_screen_2842.png"},
            {"2718", "real_app_screen_2718.png"},
            {"2566", "real_app_screen_2566.png"},
            {"2477", "real_app_screen_2477.png"},
            {"2397", "real_app_screen_2397.png"}
        };

        for (String[] pair : map) {
            File src = new File(base + pair[0] + "\\media_0.png");
            File dst = new File(art + pair[1]);
            if (src.exists()) {
                Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Copied " + pair[0] + " -> " + pair[1] + " (" + src.length() + " bytes)");
            } else {
                System.out.println("Missing " + src.getAbsolutePath());
            }
        }
    }
}
