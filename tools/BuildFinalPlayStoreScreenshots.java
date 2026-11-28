import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class BuildFinalPlayStoreScreenshots {

    static String marathiFont = "SansSerif";
    static String artifactDir = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";

    static class ScreenItem {
        String realImageFile;
        String outputFile;
        String badge;
        String title;
        String subtitle;
        Color pill1, pill2;
        Color bg1, bg2, bg3;
        Color glow;
        String popoutTitle1, popoutSub1, popoutTag1;
        Color pop1C1, pop1C2;
        String popoutTitle2, popoutSub2, popoutTag2;
        Color pop2C1, pop2C2;

        ScreenItem(String realImageFile, String outputFile, String badge, String title, String subtitle,
                   Color pill1, Color pill2, Color bg1, Color bg2, Color bg3, Color glow,
                   String popoutTitle1, String popoutSub1, String popoutTag1, Color pop1C1, Color pop1C2,
                   String popoutTitle2, String popoutSub2, String popoutTag2, Color pop2C1, Color pop2C2) {
            this.realImageFile = realImageFile;
            this.outputFile = outputFile;
            this.badge = badge;
            this.title = title;
            this.subtitle = subtitle;
            this.pill1 = pill1;
            this.pill2 = pill2;
            this.bg1 = bg1;
            this.bg2 = bg2;
            this.bg3 = bg3;
            this.glow = glow;
            this.popoutTitle1 = popoutTitle1;
            this.popoutSub1 = popoutSub1;
            this.popoutTag1 = popoutTag1;
            this.pop1C1 = pop1C1;
            this.pop1C2 = pop1C2;
            this.popoutTitle2 = popoutTitle2;
            this.popoutSub2 = popoutSub2;
            this.popoutTag2 = popoutTag2;
            this.pop2C1 = pop2C1;
            this.pop2C2 = pop2C2;
        }
    }

    public static void main(String[] args) {
        try {
            System.out.println("Building 8 Final Real App Play Store Screenshots (1080x1920)...");

            int width = 1080;
            int height = 1920;

            // Detect Marathi Font
            String[] fontNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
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
            System.out.println("Using Font: " + marathiFont);

            ScreenItem[] items = new ScreenItem[]{
                // 1. Home Calendar
                new ScreenItem(
                    "real_sc_1_calendar.png", "playstore_1_calendar.png",
                    "★  महाराष्ट्राचे लाडके पंचांग  ★",
                    "अचूक मराठी पंचांग २०२६ - २०२७",
                    "संपूर्ण महिना, तिथी, नक्षत्र, वार व सुट्ट्या एकाच नजरेत",
                    new Color(220, 38, 38), new Color(185, 28, 28),
                    new Color(24, 8, 30), new Color(98, 12, 30), new Color(38, 5, 12),
                    new Color(255, 180, 20, 55),
                    "📅 संपूर्ण महिना दर्शन", "एका क्लिकवर सण, सुट्ट्या व तिथी", "नवीन २०२६-२७",
                    new Color(239, 68, 68), new Color(185, 28, 28),
                    "⚡ सुपरफास्ट पंचांग", "सूर्योदय, सूर्यास्त व दैनिक नक्षत्र", "१००% अचूक",
                    new Color(16, 185, 129), new Color(5, 150, 105)
                ),

                // 2. Day Detail Panchang
                new ScreenItem(
                    "real_sc_2_day_detail.png", "playstore_2_panchang_detail.png",
                    "★  दैनिक पंचांग व शुभ वेळ  ★",
                    "सविस्तर दैनिक पंचांग व तिथी",
                    "सूर्योदय-सूर्यास्त, नक्षत्र, योग, करण व दैनिक राहुकाळ",
                    new Color(180, 83, 9), new Color(146, 64, 14),
                    new Color(28, 14, 8), new Color(110, 40, 15), new Color(38, 10, 6),
                    new Color(255, 160, 20, 50),
                    "🌅 सूर्योदय व सूर्यास्त", "स्थानिक शहराप्रमाणे अचूक वेळ", "अचूक गणित",
                    new Color(245, 158, 11), new Color(180, 83, 9),
                    "⚠️ दैनिक राहुकाळ", "कोणतेही काम सुरू करताना टाळा", "महत्त्वाची वेळ",
                    new Color(220, 38, 38), new Color(153, 27, 27)
                ),

                // 3. Sarafa Bazar (Gold & Silver)
                new ScreenItem(
                    "real_sc_3_gold.png", "playstore_3_gold_silver.png",
                    "★  लाईव्ह मार्केट अपडेट्स  ★",
                    "दररोजचे थेट सोने-चांदी भाव",
                    "IBJA अधिकृत २४k, २२k सोने व चांदीचे दररोजचे ताजे दर",
                    new Color(217, 119, 6), new Color(161, 98, 7),
                    new Color(30, 18, 4), new Color(115, 60, 8), new Color(42, 16, 4),
                    new Color(255, 215, 0, 60),
                    "🪙 २४k व २२k सोने भाव", "प्रति १० ग्रॅम अधिकृत मार्केट दर", "लाईव्ह दर",
                    new Color(234, 179, 8), new Color(180, 83, 9),
                    "🥈 शुद्ध चांदीचे दर", "प्रति १ किलो शुद्ध चांदीचा भाव", "दररोज ताजे",
                    new Color(148, 163, 184), new Color(71, 85, 105)
                ),

                // 4. Chaturthi & Moonrise
                new ScreenItem(
                    "real_sc_4_chaturthi.png", "playstore_4_sankashti_chaturthi.png",
                    "★  संकष्टी व अंगारकी विशेष  ★",
                    "संकष्टी चतुर्थी व चंद्रोदय वेळ",
                    "प्रत्येक महिन्यातील संकष्टी, उपवास व अचूक चंद्रोदय वेळ",
                    new Color(234, 88, 12), new Color(180, 83, 9),
                    new Color(26, 12, 12), new Color(110, 35, 12), new Color(40, 10, 6),
                    new Color(255, 160, 20, 55),
                    "🌙 चंद्रोदय अचूक वेळ", "तुमच्या शहरानुसार चंद्रोदयाची वेळ", "शहरनिहाय",
                    new Color(245, 158, 11), new Color(194, 65, 12),
                    "🌺 अंगारकी व संकष्टी", "श्री गणेश उपासना व उपवास नियम", "पुण्यकारक",
                    new Color(220, 38, 38), new Color(153, 27, 27)
                ),

                // 5. Vivah Muhurat
                new ScreenItem(
                    "real_sc_5_muhurat.png", "playstore_5_vivah_muhurat.png",
                    "★  शुभ मुहूर्त व योग  ★",
                    "विवाह, वास्तु व शुभ मुहूर्त",
                    "लग्न, गृहप्रवेश, वाहन खरेदी मुहूर्त व दैनिक शुभ चौघडिया",
                    new Color(13, 148, 136), new Color(15, 118, 110),
                    new Color(10, 24, 26), new Color(18, 85, 80), new Color(6, 32, 28),
                    new Color(20, 184, 166, 50),
                    "💍 शुभ विवाह मुहूर्त", "शास्त्रोक्त तिथी, नक्षत्र व शुभ वेळ", "२०२६-२७ मुहूर्त",
                    new Color(16, 185, 129), new Color(13, 148, 136),
                    "🏡 वास्तु व खरेदी मुहूर्त", "गृहप्रवेश, नामकरण व वाहन खरेदी", "मंगल कार्ये",
                    new Color(217, 119, 6), new Color(161, 98, 7)
                ),

                // 6. Rashi Bhavishya
                new ScreenItem(
                    "real_sc_6_rashi.png", "playstore_6_rashi_bhavishya.png",
                    "★  सर्व १२ राशींचे भविष्य  ★",
                    "दैनिक व वार्षिक राशीभविष्य",
                    "मेष ते मीन - सर्व १२ राशींचे सविस्तर भविष्य, शुभ रंग व अंक",
                    new Color(147, 51, 234), new Color(107, 33, 168),
                    new Color(22, 10, 38), new Color(85, 20, 115), new Color(28, 6, 45),
                    new Color(168, 85, 247, 50),
                    "♈ १२ राशींचे सविस्तर फळ", "नोकरी, व्यवसाय, आरोग्य व आर्थिक भविष्य", "दैनिक व वार्षिक",
                    new Color(168, 85, 247), new Color(126, 34, 206),
                    "🍀 लकी नंबर व रंग", "प्रत्येक राशीसाठी शुभ अंक व शुभ वार", "भाग्यकारक",
                    new Color(234, 179, 8), new Color(180, 83, 9)
                ),

                // 7. Aarti Sangrah
                new ScreenItem(
                    "real_sc_7_aarti.png", "playstore_7_aarti_sangrah.png",
                    "★  भक्ती व स्तोत्र संग्रह  ★",
                    "आरती संग्रह, स्तोत्रे व देवपूजा",
                    "गणपती, शंकर, देवी आरती, हनुमान चालीसा व दैनिक प्रार्थना",
                    new Color(234, 88, 12), new Color(194, 65, 12),
                    new Color(32, 14, 8), new Color(115, 48, 12), new Color(42, 14, 4),
                    new Color(251, 146, 60, 50),
                    "🪔 संपूर्ण आरती संग्रह", "सुखकर्ता दुःखहर्ता, दुर्गे दुर्घट भारी", "सर्व प्रमुख आरत्या",
                    new Color(249, 115, 22), new Color(194, 65, 12),
                    "⚡ १००% ऑफलाइन वाचन", "इंटरनेटशिवाय कुठेही भक्तीपाठ करा", "सुलभ वाचन",
                    new Color(16, 185, 129), new Color(5, 150, 105)
                ),

                // 8. Festivals & Govt Holidays
                new ScreenItem(
                    "real_sc_8_holidays.png", "playstore_8_festivals_holidays.png",
                    "★  सर्व सण, उत्सव व सुट्ट्या  ★",
                    "सण, उत्सव व शासकीय सुट्ट्या",
                    "गुढीपाडवा, दिवाळी, गणेशोत्सव, जयंत्या व सरकारी सुट्ट्यांची यादी",
                    new Color(225, 29, 72), new Color(159, 18, 57),
                    new Color(25, 6, 20), new Color(115, 15, 45), new Color(42, 4, 15),
                    new Color(255, 70, 90, 50),
                    "🚩 सर्व मराठी सण-उत्सव", "प्रत्येक सणाची तारीख व सविस्तर माहिती", "संपूर्ण यादी",
                    new Color(244, 63, 94), new Color(190, 18, 60),
                    "🏖️ शासकीय सुट्ट्या", "बँक व सरकारी सुट्ट्यांचे संपूर्ण कॅलेंडर", "अधिकृत यादी",
                    new Color(14, 165, 233), new Color(2, 132, 199)
                )
            };

            for (int i = 0; i < items.length; i++) {
                processItem(items[i], width, height, i + 1);
            }

            System.out.println("ALL 8 PLAY STORE SCREENSHOTS WITH 100% REAL SCREENS COMPLETED!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processItem(ScreenItem item, int width, int height, int index) throws Exception {
        System.out.println("Rendering Final Screenshot " + index + ": " + item.outputFile + " from " + item.realImageFile);

        // Load real screen
        File realFile = new File(artifactDir + item.realImageFile);
        if (!realFile.exists()) {
            System.err.println("ERROR: Missing real screen " + realFile.getAbsolutePath());
            return;
        }
        BufferedImage realScreen = ImageIO.read(realFile);

        // Base image
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        setRenderHints(g2);

        // 1. Background Gradient
        Point2D s = new Point2D.Float(width / 2f, 0);
        Point2D e = new Point2D.Float(width / 2f, height);
        LinearGradientPaint bg = new LinearGradientPaint(s, e, new float[]{0f, 0.45f, 1f}, new Color[]{item.bg1, item.bg2, item.bg3});
        g2.setPaint(bg);
        g2.fillRect(0, 0, width, height);

        // Radial Glow
        Point2D cg = new Point2D.Float(width / 2f, 950f);
        RadialGradientPaint rg = new RadialGradientPaint(cg, 850f, new float[]{0f, 0.55f, 1f},
            new Color[]{item.glow, new Color(item.glow.getRed(), item.glow.getGreen(), item.glow.getBlue(), 10), new Color(0, 0, 0, 0)});
        g2.setPaint(rg);
        g2.fillRect(0, 0, width, height);

        // Sunburst rays
        g2.setColor(new Color(255, 215, 0, 10));
        for (int angle = 0; angle < 360; angle += 15) {
            double r1 = Math.toRadians(angle - 3.5);
            double r2 = Math.toRadians(angle + 3.5);
            GeneralPath ray = new GeneralPath();
            ray.moveTo(width / 2, 0);
            ray.lineTo((width / 2) + 1900 * Math.cos(r1), 1900 * Math.sin(r1));
            ray.lineTo((width / 2) + 1900 * Math.cos(r2), 1900 * Math.sin(r2));
            ray.closePath();
            g2.fill(ray);
        }

        // Gold stars
        int[][] stars = {{80, 120, 16}, {1000, 140, 18}, {120, 360, 14}, {960, 380, 16}, {70, 750, 18}, {1010, 800, 20}, {60, 1250, 16}, {1020, 1300, 18}};
        for (int[] st : stars) {
            drawStar(g2, st[0], st[1], st[2], new Color(255, 230, 130, 160));
        }

        // Festive Borders
        drawBorders(g2, width, height);

        // 2. Top Header Area
        int curY = 65;
        g2.setFont(new Font(marathiFont, Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int bw = fm.stringWidth(item.badge) + 54;
        int bx = (width - bw) / 2;

        g2.setPaint(new GradientPaint(bx, curY, item.pill1, bx + bw, curY, item.pill2));
        g2.fillRoundRect(bx, curY, bw, 46, 23, 23);
        g2.setColor(new Color(255, 215, 0, 220));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(bx, curY, bw, 46, 23, 23);
        g2.setColor(Color.WHITE);
        g2.drawString(item.badge, bx + 27, curY + 31);

        curY += 72;

        // Title
        g2.setFont(new Font(marathiFont, Font.BOLD, 52));
        int tw = g2.getFontMetrics().stringWidth(item.title);
        int tx = (width - tw) / 2;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(item.title, tx + 4, curY + 54);

        g2.setPaint(new GradientPaint(tx, curY, new Color(255, 250, 215), tx, curY + 60, new Color(255, 205, 55)));
        g2.drawString(item.title, tx, curY + 50);

        curY += 72;

        // Subtitle
        g2.setFont(new Font(marathiFont, Font.BOLD, 24));
        int sw = g2.getFontMetrics().stringWidth(item.subtitle);
        int sx = (width - sw) / 2;
        g2.setColor(new Color(0, 0, 0, 140));
        g2.drawString(item.subtitle, sx + 2, curY + 28);
        g2.setColor(new Color(254, 243, 199, 240));
        g2.drawString(item.subtitle, sx, curY + 26);

        curY += 50;

        // Divider
        g2.setColor(new Color(255, 215, 0, 160));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(width / 2 - 90, curY, width / 2 + 90, curY);
        g2.fillOval(width / 2 - 4, curY - 4, 8, 8);

        curY += 32;

        // 3. 3D Smartphone Mockup with the Real Screen
        int pw = 720, ph = 1420;
        int px = (width - pw) / 2, py = curY;

        drawPhoneMockupWithRealScreen(g2, px, py, pw, ph, realScreen);

        // 4. Floating Popout Highlight Cards
        drawPopoutCard(g2, px - 35, py + 125, 330, 110,
            item.popoutTitle1, item.popoutSub1, item.popoutTag1, item.pop1C1, item.pop1C2);

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            item.popoutTitle2, item.popoutSub2, item.popoutTag2, item.pop2C1, item.pop2C2);

        g2.dispose();

        // Save
        File out = new File(artifactDir + item.outputFile);
        ImageIO.write(image, "png", out);
        System.out.println("Saved: " + out.getAbsolutePath() + " (" + out.length() + " bytes)");
    }

    private static void drawPhoneMockupWithRealScreen(Graphics2D g2, int x, int y, int w, int h, BufferedImage realScreen) {
        // Multi-level Drop Shadows
        for (int i = 24; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 6));
            g2.fillRoundRect(x - i + 12, y - i + 20, w + (i * 2), h + (i * 2), 64, 64);
        }

        // Phone Rim (Titanium Gold)
        g2.setPaint(new GradientPaint(x, y, new Color(255, 225, 120), x + w, y + h, new Color(180, 125, 25)));
        g2.fillRoundRect(x, y, w, h, 56, 56);

        // Bezel
        int bz = 10;
        g2.setColor(new Color(18, 18, 22));
        g2.fillRoundRect(x + bz, y + bz, w - (bz * 2), h - (bz * 2), 48, 48);

        // Screen area
        int pad = 18;
        int sx = x + pad, sy = y + pad, sw = w - (pad * 2), sh = h - (pad * 2);

        Shape oldClip = g2.getClip();
        g2.setClip(new RoundRectangle2D.Float(sx, sy, sw, sh, 38, 38));

        // Draw Real Screen Crop (skip device top status bar and bottom nav bar if desired, or fit nicely)
        int rsw = realScreen.getWidth();
        int rsh = realScreen.getHeight();
        // Crop: start just below status bar (~80px) and end just above navigation gesture bar (~70px)
        int cropTop = 75;
        int cropBot = rsh - 70;
        g2.drawImage(realScreen, sx, sy, sx + sw, sy + sh, 0, cropTop, rsw, cropBot, null);

        // Diagonal Glass Reflection Sheen
        g2.setPaint(new GradientPaint(sx, sy, new Color(255, 255, 255, 45), sx + sw, sy + (sh / 2), new Color(255, 255, 255, 0)));
        GeneralPath gloss = new GeneralPath();
        gloss.moveTo(sx, sy);
        gloss.lineTo(sx + sw, sy);
        gloss.lineTo(sx + (sw / 3), sy + sh);
        gloss.lineTo(sx, sy + (sh / 2));
        gloss.closePath();
        g2.fill(gloss);

        g2.setClip(oldClip);

        // Phone Top Speaker / Punch Hole
        int pw = 120, ph = 22;
        g2.setColor(new Color(15, 15, 18));
        g2.fillRoundRect(x + (w - pw) / 2, y + 26, pw, ph, 11, 11);
        g2.setColor(new Color(30, 45, 80));
        g2.fillOval(x + (w - pw) / 2 + pw - 32, y + 30, 14, 14);
    }

    private static void drawPopoutCard(Graphics2D g2, int x, int y, int w, int h, String title, String sub, String badge, Color c1, Color c2) {
        // Shadow
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(x + 6, y + 8, w, h, 22, 22);

        // Body
        g2.setColor(new Color(255, 255, 255));
        g2.fillRoundRect(x, y, w, h, 22, 22);
        g2.setColor(c1);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(x, y, w, h, 22, 22);

        // Badge Pill inside
        g2.setPaint(new GradientPaint(x + 18, y + 14, c1, x + 150, y + 14, c2));
        g2.fillRoundRect(x + 18, y + 14, 120, 28, 14, 14);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(marathiFont, Font.BOLD, 15));
        g2.drawString(badge, x + 30, y + 33);

        // Title
        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font(marathiFont, Font.BOLD, 21));
        g2.drawString(title, x + 18, y + 68);

        // Sub
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font(marathiFont, Font.PLAIN, 15));
        g2.drawString(sub, x + 18, y + 94);
    }

    private static void setRenderHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static void drawStar(Graphics2D g2, int cx, int cy, int size, Color c) {
        g2.setColor(c);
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

    private static void drawBorders(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(255, 215, 0, 100));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(20, 20, width - 40, height - 40, 32, 32);

        g2.setColor(new Color(255, 215, 0, 45));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(28, 28, width - 56, height - 56, 24, 24);
    }
}
