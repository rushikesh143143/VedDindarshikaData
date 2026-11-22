import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GeneratePlayStoreScreenshots {

    public static void main(String[] args) {
        try {
            System.out.println("Generating 9:16 Google Play Store Phone Screenshots (1080x1920)...");

            File outDir = new File("play_store_screenshots");
            if (!outDir.exists()) {
                outDir.mkdirs();
            }

            // Find best Devanagari font
            String[] fontNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            String devanagariFont = "SansSerif";
            String[] preferredFonts = {"Nirmala UI", "Mangal", "Kokila", "Aparajita", "Utsaah", "Segoe UI", "Arial Unicode MS"};
            for (String pref : preferredFonts) {
                for (String avail : fontNames) {
                    if (avail.equalsIgnoreCase(pref)) {
                        devanagariFont = avail;
                        break;
                    }
                }
                if (!devanagariFont.equals("SansSerif")) break;
            }
            System.out.println("Using Font for Headers: " + devanagariFont);

            int targetW = 1080;
            int targetH = 1920; // Exact 9:16 aspect ratio

            String[][] configs = {
                {
                    "raw_screen_1.png",
                    "screenshot_1_calendar.png",
                    "अस्सल मराठी दिनदर्शिका २०२६ - २०२७",
                    "संपूर्ण महिना, सण-उत्सव व तिथी एका दृष्टिक्षेपात"
                },
                {
                    "raw_screen_2.png",
                    "screenshot_2_panchang.png",
                    "दैनिक पंचांग व शुभ मुहूर्त",
                    "सूर्योदय, सूर्यास्त, नक्षत्र, योग, करण व राहुकाळ"
                },
                {
                    "raw_screen_3.png",
                    "screenshot_3_status_maker.png",
                    "व्हॉट्सअ‍ॅप स्टेटस मेकर",
                    "रोजचे पंचांग, सुविचार व सण शुभेच्छा एका क्लिकवर शेअर करा"
                },
                {
                    "raw_screen_4.png",
                    "screenshot_4_backpage.png",
                    "सण, सुट्ट्या व विवाह मुहूर्त",
                    "अस्सल कालनिर्णय मागील पान व शुभ तिथींची यादी"
                },
                {
                    "raw_screen_5.png",
                    "screenshot_5_notes.png",
                    "व्यक्तिगत नोंदी व दिनविशेष",
                    "महत्त्वाच्या कामांच्या नोंदी व आठवणी सुरक्षित ठेवा"
                }
            };

            for (int idx = 0; idx < configs.length; idx++) {
                String rawName = configs[idx][0];
                String outName = configs[idx][1];
                String headline = configs[idx][2];
                String subline = configs[idx][3];

                File rawFile = new File(rawName);
                if (!rawFile.exists()) {
                    System.err.println("File not found: " + rawName);
                    continue;
                }

                BufferedImage rawImg = ImageIO.read(rawFile);
                int rawW = rawImg.getWidth();
                int rawH = rawImg.getHeight();

                // -------------------------------------------------------------
                // Option A: Marketing Showcase Screenshot (1080 x 1920, 9:16)
                // -------------------------------------------------------------
                BufferedImage canvas = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = canvas.createGraphics();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                // 1. Festive Background Gradient (Royal Maroon to Deep Saffron)
                GradientPaint bgGrad = new GradientPaint(
                    0, 0, new Color(0x6E, 0x08, 0x08), // Rich Royal Maroon
                    0, targetH, new Color(0x2A, 0x04, 0x04)  // Dark Velvet Maroon
                );
                g2.setPaint(bgGrad);
                g2.fillRect(0, 0, targetW, targetH);

                // Subtle auspicious radial glow in header area
                RadialGradientPaint glow = new RadialGradientPaint(
                    new Point2D.Float(targetW / 2f, 130f),
                    450f,
                    new float[]{0f, 0.7f, 1f},
                    new Color[]{new Color(255, 160, 0, 70), new Color(255, 100, 0, 20), new Color(255, 100, 0, 0)}
                );
                g2.setPaint(glow);
                g2.fill(new Rectangle2D.Float(0, 0, targetW, 350));

                // 2. Header Text: Headline
                Font titleFont = new Font(devanagariFont, Font.BOLD, 52);
                g2.setFont(titleFont);
                FontMetrics fmTitle = g2.getFontMetrics();
                int titleX = (targetW - fmTitle.stringWidth(headline)) / 2;
                int titleY = 115;

                // Title Drop Shadow
                g2.setColor(new Color(0, 0, 0, 180));
                g2.drawString(headline, titleX + 2, titleY + 3);

                // Title Gold Gradient Fill
                LinearGradientPaint goldText = new LinearGradientPaint(
                    new Point2D.Float(titleX, titleY - 45),
                    new Point2D.Float(titleX, titleY),
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(0xFF, 0xFF, 0xF5), new Color(0xFF, 0xE4, 0x8A), new Color(0xFF, 0xC1, 0x07)}
                );
                g2.setPaint(goldText);
                g2.drawString(headline, titleX, titleY);

                // 3. Header Text: Subtitle
                Font subFont = new Font(devanagariFont, Font.PLAIN, 28);
                g2.setFont(subFont);
                FontMetrics fmSub = g2.getFontMetrics();
                int subX = (targetW - fmSub.stringWidth(subline)) / 2;
                int subY = 175;

                g2.setColor(new Color(0, 0, 0, 150));
                g2.drawString(subline, subX + 1, subY + 2);

                g2.setColor(new Color(0xFF, 0xFA, 0xDC));
                g2.drawString(subline, subX, subY);

                // Auspicious golden divider line with diamond
                int divY = 205;
                g2.setColor(new Color(255, 215, 0, 90));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(targetW / 2 - 200, divY, targetW / 2 + 200, divY);

                Path2D.Float diamond = new Path2D.Float();
                diamond.moveTo(targetW / 2f, divY - 5);
                diamond.lineTo(targetW / 2f + 5, divY);
                diamond.lineTo(targetW / 2f, divY + 5);
                diamond.lineTo(targetW / 2f - 5, divY);
                diamond.closePath();
                g2.setColor(new Color(0xFF, 0xD7, 0x00));
                g2.fill(diamond);

                // 4. Phone Screen Showcase (Bezel & Clean Crop)
                // Device Screen area: Y from 240 to 1920
                // Width = 940 (leaving 70px on each side)
                int phoneX = 70;
                int phoneY = 240;
                int phoneW = 940;
                int phoneH = targetH - phoneY + 40; // flows slightly down off-screen

                // Soft phone drop shadow
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fill(new RoundRectangle2D.Float(phoneX - 8, phoneY - 8, phoneW + 16, phoneH + 16, 56, 56));

                // Phone Outer Bezel (Sleek Dark Titanium / Gold Rim)
                GradientPaint bezelGrad = new GradientPaint(
                    phoneX, phoneY, new Color(0xFF, 0xD7, 0x00),
                    phoneX + phoneW, phoneY + phoneH, new Color(0x70, 0x40, 0x00)
                );
                g2.setPaint(bezelGrad);
                g2.setStroke(new BasicStroke(4.0f));
                g2.draw(new RoundRectangle2D.Float(phoneX - 4, phoneY - 4, phoneW + 8, phoneH + 8, 48, 48));

                // Inner Phone Screen (clipped to rounded rectangle)
                Shape phoneClip = new RoundRectangle2D.Float(phoneX, phoneY, phoneW, phoneH, 44, 44);
                Shape oldClip = g2.getClip();
                g2.setClip(phoneClip);

                // Crop out the top ~100px Android status bar (battery/wifi) to show pure clean app UI
                int cropTop = 100;
                int cropBottom = 2320;
                int cropH = cropBottom - cropTop;

                BufferedImage croppedApp = rawImg.getSubimage(0, cropTop, rawW, cropH);
                g2.drawImage(croppedApp, phoneX, phoneY, phoneW, (int)(phoneW * ((double)cropH / rawW)), null);

                g2.setClip(oldClip);
                g2.dispose();

                // Save showcase screenshot
                File outFile = new File(outDir, outName);
                ImageIO.write(canvas, "PNG", outFile);
                System.out.println("Created: " + outFile.getAbsolutePath() + " (" + (outFile.length() / 1024) + " KB)");

                // -------------------------------------------------------------
                // Option B: Pure 9:16 Raw In-App Screenshot (1080 x 1920)
                // -------------------------------------------------------------
                // In case the user also wants standard full-bleed 1080x1920 screenshots
                BufferedImage plainCanvas = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
                Graphics2D gPlain = plainCanvas.createGraphics();
                gPlain.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                // Crop raw 1080x2400 to exact 1080x1920 centered
                int plainCropY = 60; // cut status bar
                BufferedImage plainSub = rawImg.getSubimage(0, plainCropY, rawW, (int)(rawW * (16.0 / 9.0)));
                gPlain.drawImage(plainSub, 0, 0, targetW, targetH, null);
                gPlain.dispose();

                File plainFile = new File(outDir, "plain_" + outName);
                ImageIO.write(plainCanvas, "PNG", plainFile);
                System.out.println("Created Plain 9:16: " + plainFile.getAbsolutePath());
            }

            System.out.println("ALL 5 GOOGLE PLAY STORE SCREENSHOTS GENERATED SUCCESSFULLY!");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
