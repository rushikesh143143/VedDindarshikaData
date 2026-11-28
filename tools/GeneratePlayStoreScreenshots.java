import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GeneratePlayStoreScreenshots {

    public static void main(String[] args) {
        try {
            System.out.println("Generating 6 Ultra-Premium Play Store Screenshots (1080x1920)...");

            int width = 1080;
            int height = 1920;

            // Font selection with Marathi support
            String[] fontNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            String marathiFont = "SansSerif";
            String[] preferredFonts = {"Nirmala UI", "Mangal", "Kokila", "Aparajita", "Utsaah", "Segoe UI", "Arial Unicode MS"};
            for (String pref : preferredFonts) {
                for (String avail : fontNames) {
                    if (avail.equalsIgnoreCase(pref)) {
                        marathiFont = avail;
                        break;
                    }
                }
                if (!marathiFont.equals("SansSerif")) break;
            }
            System.out.println("Using Devanagari Font: " + marathiFont);

            String artifactDir = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";

            // Load available screen captures
            BufferedImage scrCalendar = safeReadImage(artifactDir + "version_37_pages_sync.png");
            BufferedImage scrChaturthi = safeReadImage(artifactDir + "detail_chaturthi_ganesha.png");
            BufferedImage scrEkadashi = safeReadImage(artifactDir + "fixed_detail_ekadashi.png");
            BufferedImage scrPournima = safeReadImage(artifactDir + "detail_pournima_golden_moon.png");
            BufferedImage scrAmavasya = safeReadImage(artifactDir + "fixed_detail_amavasya.png");
            BufferedImage scrHomeGrid = safeReadImage(artifactDir + "home_grid_new_icons.png");
            BufferedImage logo = safeReadImage(artifactDir + "new_festive_logo.png");

            // Fallback chain
            if (scrCalendar == null) scrCalendar = scrHomeGrid;
            if (scrChaturthi == null) scrChaturthi = scrCalendar;
            if (scrEkadashi == null) scrEkadashi = scrCalendar;
            if (scrPournima == null) scrPournima = scrCalendar;
            if (scrAmavasya == null) scrAmavasya = scrCalendar;
            if (scrHomeGrid == null) scrHomeGrid = scrCalendar;

            // Define the 6 Play Store Showcase Items
            ScreenshotSpec[] specs = new ScreenshotSpec[]{
                // 1. Main Calendar & Panchang
                new ScreenshotSpec(
                    "playstore_screenshot_1_calendar.png",
                    "★  महाराष्ट्राचे लोकप्रिय पंचांग  ★",
                    "अचूक मराठी पंचांग २०२६ - २०२७",
                    "संपूर्ण महिना, तिथी, नक्षत्र, वार व सुट्ट्या एकाच नजरेत",
                    new Color(220, 38, 38), new Color(185, 28, 28), // Pill Grad
                    new Color(25, 10, 35), new Color(95, 12, 28), new Color(45, 6, 14), // BG
                    new Color(255, 160, 20, 50), // Glow
                    "🔥 २०२६-२०२७ संपूर्ण", "✨ अचूक सूर्योदय-सूर्यास्त",
                    scrCalendar,
                    0, 100, 120 // Screen crop
                ),

                // 2. Festivals & Holidays
                new ScreenshotSpec(
                    "playstore_screenshot_2_festivals.png",
                    "★  सर्व सण, उत्सव व सुट्ट्या  ★",
                    "सण, उत्सव व शासकीय सुट्ट्या",
                    "गुढीपाडवा, दिवाळी, गणेशोत्सव, जयंत्या व सरकारी सुट्ट्यांची यादी",
                    new Color(225, 29, 72), new Color(159, 18, 57),
                    new Color(18, 8, 26), new Color(110, 15, 35), new Color(40, 5, 12),
                    new Color(255, 80, 80, 45),
                    "🚩 सर्व हिंदू सण व उत्सव", "📅 शासकीय सुट्ट्या यादी",
                    scrHomeGrid != null ? scrHomeGrid : scrCalendar,
                    0, 80, 100
                ),

                // 3. Chaturthi, Moonrise & Fasting
                new ScreenshotSpec(
                    "playstore_screenshot_3_chaturthi.png",
                    "★  संकष्टी व अंगारकी विशेष  ★",
                    "संकष्टी चतुर्थी व चंद्रोदय वेळ",
                    "प्रत्येक महिन्यातील संकष्टी, उपवास व अचूक चंद्रोदय वेळ",
                    new Color(217, 119, 6), new Color(180, 83, 9),
                    new Color(24, 12, 10), new Color(90, 25, 10), new Color(38, 8, 6),
                    new Color(255, 180, 20, 55),
                    "🌙 अचूक चंद्रोदय वेळ", "🕉️ अंगारकी व संकष्टी",
                    scrChaturthi,
                    0, 50, 80
                ),

                // 4. Live Gold & Silver Rates
                new ScreenshotSpec(
                    "playstore_screenshot_4_gold_rates.png",
                    "★  थेट मार्केट अपडेट्स  ★",
                    "दररोजचे थेट सोने-चांदी भाव",
                    "IBJA अधिकृत २४k, २२k सोने व चांदीचे दररोजचे ताजे दर",
                    new Color(202, 138, 4), new Color(161, 98, 7),
                    new Color(28, 16, 6), new Color(96, 45, 8), new Color(35, 14, 4),
                    new Color(255, 215, 0, 55),
                    "💰 २४k व २२k सोने भाव", "📈 थेट चांदीचे दर",
                    scrPournima,
                    0, 50, 80
                ),

                // 5. Ekadashi, Pournima & Muhurat
                new ScreenshotSpec(
                    "playstore_screenshot_5_muhurat.png",
                    "★  शुभ मुहूर्त व दैनिक राहुकाळ  ★",
                    "एकादशी, पौर्णिमा व शुभ मुहूर्त",
                    "विवाह, गृहप्रवेश मुहूर्त, वारकरी एकादशी पारणे व दैनिक राहुकाळ",
                    new Color(13, 148, 136), new Color(15, 118, 110),
                    new Color(10, 20, 24), new Color(18, 75, 70), new Color(8, 28, 26),
                    new Color(20, 184, 166, 45),
                    "⏰ विवाह व वास्तु मुहूर्त", "🌸 एकादशी पारणे वेळ",
                    scrEkadashi,
                    0, 50, 80
                ),

                // 6. Offline Support & Fast Performance
                new ScreenshotSpec(
                    "playstore_screenshot_6_offline.png",
                    "★  १००% मोफत व सुरक्षित  ★",
                    "१००% ऑफलाइन व सुपरफास्ट",
                    "इंटरनेटशिवाय अखंड चालणारे • हलके, वेगवान व बॅटरी बचत",
                    new Color(2, 132, 199), new Color(3, 105, 161),
                    new Color(10, 16, 32), new Color(14, 46, 88), new Color(6, 18, 38),
                    new Color(56, 189, 248, 45),
                    "⚡ इंटरनेटशिवाय चालते", "🔒 सुरक्षित व हलके ॲप",
                    scrAmavasya,
                    0, 50, 80
                )
            };

            for (int i = 0; i < specs.length; i++) {
                renderScreenshot(specs[i], width, height, marathiFont, artifactDir, logo, i + 1);
            }

            System.out.println("ALL 6 PLAY STORE SCREENSHOTS GENERATED SUCCESSFULLY!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BufferedImage safeReadImage(String path) {
        try {
            File f = new File(path);
            if (f.exists() && f.length() > 0) {
                return ImageIO.read(f);
            }
        } catch (Exception ignored) {}
        return null;
    }

    // Spec Data Class
    static class ScreenshotSpec {
        String fileName;
        String badgeText;
        String titleText;
        String subtitleText;
        Color pillGrad1, pillGrad2;
        Color bgTop, bgMid, bgBot;
        Color auraGlow;
        String floatBadgeLeft;
        String floatBadgeRight;
        BufferedImage screenImg;
        int cropX, cropY, cropBottom;

        ScreenshotSpec(String fileName, String badgeText, String titleText, String subtitleText,
                       Color pillGrad1, Color pillGrad2, Color bgTop, Color bgMid, Color bgBot,
                       Color auraGlow, String floatBadgeLeft, String floatBadgeRight,
                       BufferedImage screenImg, int cropX, int cropY, int cropBottom) {
            this.fileName = fileName;
            this.badgeText = badgeText;
            this.titleText = titleText;
            this.subtitleText = subtitleText;
            this.pillGrad1 = pillGrad1;
            this.pillGrad2 = pillGrad2;
            this.bgTop = bgTop;
            this.bgMid = bgMid;
            this.bgBot = bgBot;
            this.auraGlow = auraGlow;
            this.floatBadgeLeft = floatBadgeLeft;
            this.floatBadgeRight = floatBadgeRight;
            this.screenImg = screenImg;
            this.cropX = cropX;
            this.cropY = cropY;
            this.cropBottom = cropBottom;
        }
    }

    // Render single screenshot
    private static void renderScreenshot(ScreenshotSpec spec, int width, int height, String marathiFont,
                                         String artifactDir, BufferedImage logo, int index) throws Exception {
        System.out.println("Rendering Screenshot " + index + ": " + spec.fileName + "...");

        // TYPE_INT_RGB (Google Play Console strictly requires no alpha transparency)
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();

        // Antialiasing and high quality
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // 1. Dynamic Rich Background Gradient
        Point2D start = new Point2D.Float(width / 2f, 0);
        Point2D end = new Point2D.Float(width / 2f, height);
        float[] fractions = {0.0f, 0.45f, 1.0f};
        Color[] colors = {spec.bgTop, spec.bgMid, spec.bgBot};
        LinearGradientPaint bgPaint = new LinearGradientPaint(start, end, fractions, colors);
        g2.setPaint(bgPaint);
        g2.fillRect(0, 0, width, height);

        // Radiant Center Aura Glow
        Point2D centerGlow = new Point2D.Float(width / 2f, 950f);
        float radius = 800f;
        float[] radFractions = {0.0f, 0.55f, 1.0f};
        Color[] radColors = {spec.auraGlow, new Color(spec.auraGlow.getRed(), spec.auraGlow.getGreen(), spec.auraGlow.getBlue(), 12), new Color(0, 0, 0, 0)};
        RadialGradientPaint radialGlow = new RadialGradientPaint(centerGlow, radius, radFractions, radColors);
        g2.setPaint(radialGlow);
        g2.fillRect(0, 0, width, height);

        // Subtle Sunburst Ray Pattern
        g2.setColor(new Color(255, 215, 0, 10));
        int rayCenterX = width / 2;
        int rayCenterY = 0;
        for (int angle = 0; angle < 360; angle += 15) {
            double rad1 = Math.toRadians(angle - 3.5);
            double rad2 = Math.toRadians(angle + 3.5);
            int rayLen = 1900;
            GeneralPath ray = new GeneralPath();
            ray.moveTo(rayCenterX, rayCenterY);
            ray.lineTo(rayCenterX + rayLen * Math.cos(rad1), rayCenterY + rayLen * Math.sin(rad1));
            ray.lineTo(rayCenterX + rayLen * Math.cos(rad2), rayCenterY + rayLen * Math.sin(rad2));
            ray.closePath();
            g2.fill(ray);
        }

        // Floating Gold Sparkles
        int[][] stars = {
            {80, 120, 16}, {1000, 140, 18}, {120, 360, 14}, {960, 380, 16},
            {70, 750, 18}, {1010, 800, 20}, {60, 1250, 16}, {1020, 1300, 18},
            {100, 1750, 16}, {980, 1780, 18}
        };
        for (int[] s : stars) {
            drawShiningStar(g2, s[0], s[1], s[2], new Color(255, 230, 130, 160));
        }

        // Outer Ornamental Border
        drawFestiveBorder(g2, width, height);

        // 2. Header Section (Y: 60 to 360)
        int curY = 65;

        // Top Feature Pill
        g2.setFont(new Font(marathiFont, Font.BOLD, 22));
        FontMetrics fmPill = g2.getFontMetrics();
        int pillW = fmPill.stringWidth(spec.badgeText) + 54;
        int pillH = 46;
        int pillX = (width - pillW) / 2;

        GradientPaint pillGrad = new GradientPaint(pillX, curY, spec.pillGrad1, pillX + pillW, curY, spec.pillGrad2);
        g2.setPaint(pillGrad);
        g2.fillRoundRect(pillX, curY, pillW, pillH, 23, 23);
        g2.setColor(new Color(255, 215, 0, 210));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(pillX, curY, pillW, pillH, 23, 23);

        g2.setColor(Color.WHITE);
        g2.drawString(spec.badgeText, pillX + 27, curY + 31);

        curY += 72;

        // Main Title (Golden Gradient + 3D Shadow)
        g2.setFont(new Font(marathiFont, Font.BOLD, 52));
        FontMetrics fmTitle = g2.getFontMetrics();
        int titleW = fmTitle.stringWidth(spec.titleText);
        int titleX = (width - titleW) / 2;

        // 3D Drop Shadow
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(spec.titleText, titleX + 4, curY + 54);

        // Title Gradient
        GradientPaint titleGrad = new GradientPaint(
            titleX, curY, new Color(255, 250, 215),
            titleX, curY + 60, new Color(255, 205, 55)
        );
        g2.setPaint(titleGrad);
        g2.drawString(spec.titleText, titleX, curY + 50);

        curY += 72;

        // Subtitle (Crisp White/Off-white with soft shadow)
        g2.setFont(new Font(marathiFont, Font.BOLD, 24));
        FontMetrics fmSub = g2.getFontMetrics();
        int subW = fmSub.stringWidth(spec.subtitleText);
        int subX = (width - subW) / 2;

        g2.setColor(new Color(0, 0, 0, 140));
        g2.drawString(spec.subtitleText, subX + 2, curY + 28);
        g2.setColor(new Color(254, 243, 199, 240));
        g2.drawString(spec.subtitleText, subX, curY + 26);

        curY += 52;

        // Small Gold Divider Accent
        int divW = 180;
        int divX = (width - divW) / 2;
        g2.setColor(new Color(255, 215, 0, 160));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(divX, curY, divX + divW, curY);
        g2.fillOval(width / 2 - 4, curY - 4, 8, 8);

        curY += 32;

        // 3. Grand 3D Smartphone Device Mockup (Y: ~430 to 1840)
        // Scaled to prominent showcase size: Width 720, Height 1400 (sticks slightly below bottom edge for modern app mockup style)
        int phoneW = 720;
        int phoneH = 1420;
        int phoneX = (width - phoneW) / 2;
        int phoneY = curY;

        draw3DGrandMockup(g2, phoneX, phoneY, phoneW, phoneH, spec.screenImg, spec.cropX, spec.cropY, spec.cropBottom);

        // 4. Floating 3D Pills / Feature Badges overlapping phone
        // Left Badge
        if (spec.floatBadgeLeft != null && !spec.floatBadgeLeft.isEmpty()) {
            int b1X = phoneX - 25;
            int b1Y = phoneY + 120;
            drawFloatingBadge(g2, b1X, b1Y, spec.floatBadgeLeft, spec.pillGrad1, spec.pillGrad2, marathiFont);
        }

        // Right Badge
        if (spec.floatBadgeRight != null && !spec.floatBadgeRight.isEmpty()) {
            g2.setFont(new Font(marathiFont, Font.BOLD, 20));
            int b2W = g2.getFontMetrics().stringWidth(spec.floatBadgeRight) + 40;
            int b2X = phoneX + phoneW - b2W + 25;
            int b2Y = phoneY + 240;
            drawFloatingBadge(g2, b2X, b2Y, spec.floatBadgeRight, new Color(16, 185, 129), new Color(5, 150, 105), marathiFont);
        }

        // Clean up
        g2.dispose();

        // Write to destination
        File outFile = new File(artifactDir + spec.fileName);
        ImageIO.write(image, "png", outFile);
        System.out.println("Saved: " + outFile.getAbsolutePath() + " (" + outFile.length() + " bytes)");
    }

    // Helper: Draw Grand 3D Phone Mockup
    private static void draw3DGrandMockup(Graphics2D g2, int x, int y, int w, int h,
                                         BufferedImage screenshot, int cropX, int cropY, int cropBottom) {
        // Multi-level Drop Shadow
        for (int i = 24; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 6));
            g2.fillRoundRect(x - i + 12, y - i + 20, w + (i * 2), h + (i * 2), 64, 64);
        }

        // Phone Outer Rim (Titanium Gold Gradient)
        GradientPaint rimGrad = new GradientPaint(
            x, y, new Color(255, 225, 120),
            x + w, y + h, new Color(180, 125, 25)
        );
        g2.setPaint(rimGrad);
        g2.fillRoundRect(x, y, w, h, 56, 56);

        // Phone Inner Bezel (Deep Black Matte)
        int bezel = 10;
        g2.setColor(new Color(18, 18, 22));
        g2.fillRoundRect(x + bezel, y + bezel, w - (bezel * 2), h - (bezel * 2), 48, 48);

        // Screen Dimensions
        int scrPad = 18;
        int scrX = x + scrPad;
        int scrY = y + scrPad;
        int scrW = w - (scrPad * 2);
        int scrH = h - (scrPad * 2);

        if (screenshot != null) {
            Shape oldClip = g2.getClip();
            RoundRectangle2D screenShape = new RoundRectangle2D.Float(scrX, scrY, scrW, scrH, 38, 38);
            g2.setClip(screenShape);

            int sw = screenshot.getWidth();
            int sh = screenshot.getHeight();
            int srcTop = cropY;
            int srcBot = sh - cropBottom;
            if (srcBot <= srcTop) srcBot = sh;

            g2.drawImage(screenshot, scrX, scrY, scrX + scrW, scrY + scrH,
                         cropX, srcTop, sw, srcBot, null);

            // Realistic Diagonal Glass Reflection
            GradientPaint glassSheen = new GradientPaint(
                scrX, scrY, new Color(255, 255, 255, 45),
                scrX + scrW, scrY + (scrH / 2), new Color(255, 255, 255, 0)
            );
            g2.setPaint(glassSheen);
            GeneralPath gloss = new GeneralPath();
            gloss.moveTo(scrX, scrY);
            gloss.lineTo(scrX + scrW, scrY);
            gloss.lineTo(scrX + (scrW / 3), scrY + scrH);
            gloss.lineTo(scrX, scrY + (scrH / 2));
            gloss.closePath();
            g2.fill(gloss);

            g2.setClip(oldClip);
        } else {
            // Placeholder empty screen
            g2.setColor(new Color(255, 255, 255));
            g2.fillRoundRect(scrX, scrY, scrW, scrH, 38, 38);
        }

        // Camera Punch Hole & Top Speaker Grill
        int punchW = 120;
        int punchH = 22;
        int punchX = x + (w - punchW) / 2;
        int punchY = y + 26;
        g2.setColor(new Color(15, 15, 18));
        g2.fillRoundRect(punchX, punchY, punchW, punchH, 11, 11);

        g2.setColor(new Color(30, 45, 80));
        g2.fillOval(punchX + punchW - 32, punchY + 4, 14, 14);
    }

    // Helper: Draw 3D Floating Feature Badge
    private static void drawFloatingBadge(Graphics2D g2, int x, int y, String text, Color c1, Color c2, String fontName) {
        g2.setFont(new Font(fontName, Font.BOLD, 21));
        FontMetrics fm = g2.getFontMetrics();
        int bw = fm.stringWidth(text) + 40;
        int bh = 48;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRoundRect(x + 5, y + 6, bw, bh, 24, 24);

        // Body
        GradientPaint bg = new GradientPaint(x, y, c1, x + bw, y, c2);
        g2.setPaint(bg);
        g2.fillRoundRect(x, y, bw, bh, 24, 24);

        // Border
        g2.setColor(new Color(255, 255, 255, 220));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRoundRect(x, y, bw, bh, 24, 24);

        // Text
        g2.setColor(Color.WHITE);
        g2.drawString(text, x + 20, y + 32);
    }

    // Helper: Draw Star
    private static void drawShiningStar(Graphics2D g2, int cx, int cy, int size, Color color) {
        g2.setColor(color);
        GeneralPath star = new GeneralPath();
        star.moveTo(cx, cy - size);
        star.quadTo(cx, cy, cx + size, cy);
        star.quadTo(cx, cy, cx, cy + size);
        star.quadTo(cx, cy, cx - size, cy);
        star.quadTo(cx, cy, cx, cy - size);
        star.closePath();
        g2.fill(star);

        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 2, cy - 2, 4, 4);
    }

    // Helper: Festive Border
    private static void drawFestiveBorder(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(255, 215, 0, 100));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(20, 20, width - 40, height - 40, 32, 32);

        g2.setColor(new Color(255, 215, 0, 45));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(28, 28, width - 56, height - 56, 24, 24);

        int[][] corners = {
            {28, 28, 1, 1},
            {width - 28, 28, -1, 1},
            {28, height - 28, 1, -1},
            {width - 28, height - 28, -1, -1}
        };

        g2.setColor(new Color(255, 215, 0, 160));
        g2.setStroke(new BasicStroke(2f));
        for (int[] c : corners) {
            int cx = c[0];
            int cy = c[1];
            int dx = c[2];
            int dy = c[3];
            g2.drawLine(cx, cy + (dy * 30), cx, cy);
            g2.drawLine(cx, cy, cx + (dx * 30), cy);
            g2.drawOval(cx + (dx * 6) - 4, cy + (dy * 6) - 4, 8, 8);
        }
    }
}
