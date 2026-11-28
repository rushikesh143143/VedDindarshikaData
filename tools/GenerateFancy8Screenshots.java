import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GenerateFancy8Screenshots {

    static String marathiFont = "SansSerif";
    static String artifactDir = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";
    static BufferedImage cachedCalendar = null;
    static BufferedImage cachedChaturthi = null;
    static BufferedImage cachedLogo = null;

    public static void main(String[] args) {
        try {
            System.out.println("Generating 8 Ultra-Fancy Play Store Screenshots (1080x1920)...");

            int width = 1080;
            int height = 1920;

            // Detect Devanagari Font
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
            System.out.println("Using Devanagari Font: " + marathiFont);

            cachedCalendar = safeReadImage(artifactDir + "version_37_pages_sync.png");
            cachedChaturthi = safeReadImage(artifactDir + "detail_chaturthi_ganesha.png");
            cachedLogo = safeReadImage(artifactDir + "new_festive_logo.png");

            // Generate each of the 8 unique feature screenshots
            generateScreen1_Calendar(width, height);
            generateScreen2_PanchangDetail(width, height);
            generateScreen3_GoldSilver(width, height);
            generateScreen4_Festivals(width, height);
            generateScreen5_Sankashti(width, height);
            generateScreen6_Muhurat(width, height);
            generateScreen7_RashiBhavishya(width, height);
            generateScreen8_AartiSangrah(width, height);

            System.out.println("ALL 8 ULTRA-FANCY SCREENSHOTS CREATED SUCCESSFULLY!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BufferedImage safeReadImage(String path) {
        try {
            File f = new File(path);
            if (f.exists() && f.length() > 0) return ImageIO.read(f);
        } catch (Exception ignored) {}
        return null;
    }

    // =========================================================================
    // SCREENSHOT 1: मुख्य कॅलेंडर व पंचांग (Calendar Grid)
    // =========================================================================
    static void generateScreen1_Calendar(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  महाराष्ट्राचे अग्रगण्य पंचांग  ★",
            "अचूक मराठी पंचांग २०२६ - २०२७",
            "संपूर्ण महिना, तिथी, नक्षत्र, वार व सुट्ट्या एकाच नजरेत",
            new Color(220, 38, 38), new Color(185, 28, 28),
            new Color(24, 8, 30), new Color(98, 12, 30), new Color(38, 5, 12),
            new Color(255, 180, 20, 55)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Render Phone with Main Calendar Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        if (cachedCalendar != null) {
            sg.drawImage(cachedCalendar, 0, 0, screen.getWidth(), screen.getHeight(),
                         0, 100, cachedCalendar.getWidth(), cachedCalendar.getHeight() - 100, null);
        }
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 120, 320, 110,
            "📅 संपूर्ण महिना दर्शन", "एका क्लिकवर सण, सुट्ट्या व तिथी", "नवीन २०२६-२७",
            new Color(239, 68, 68), new Color(185, 28, 28));

        drawPopoutCard(g2, px + pw - 285, py + ph - 250, 320, 110,
            "⚡ सुपरफास्ट पंचांग", "सूर्योदय, सूर्यास्त व दैनिक नक्षत्र", "१००% अचूक",
            new Color(16, 185, 129), new Color(5, 150, 105));

        g2.dispose();
        saveImage(img, "playstore_1_calendar.png");
    }

    // =========================================================================
    // SCREENSHOT 2: दैनिक सविस्तर पंचांग (Day Detail Panchang)
    // =========================================================================
    static void generateScreen2_PanchangDetail(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  दैनिक पंचांग व शुभ वेळ  ★",
            "सविस्तर दैनिक पंचांग व तिथी",
            "सूर्योदय-सूर्यास्त, नक्षत्र, योग, करण व दैनिक राहुकाळ",
            new Color(180, 83, 9), new Color(146, 64, 14),
            new Color(28, 14, 8), new Color(110, 40, 15), new Color(38, 10, 6),
            new Color(255, 160, 20, 50)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Day Detail Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderPanchangDetailAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 140, 330, 110,
            "🌅 सूर्योदय व सूर्यास्त", "स्थानिक शहराप्रमाणे अचूक वेळ", "अचूक गणित",
            new Color(245, 158, 11), new Color(180, 83, 9));

        drawPopoutCard(g2, px + pw - 295, py + ph - 260, 330, 110,
            "⚠️ दैनिक राहुकाळ", "कोणतेही नवीन काम सुरू करताना टाळा", "महत्त्वाची वेळ",
            new Color(220, 38, 38), new Color(153, 27, 27));

        g2.dispose();
        saveImage(img, "playstore_2_panchang_detail.png");
    }

    // =========================================================================
    // SCREENSHOT 3: थेट सोने-चांदी भाव (Live Gold & Silver Rates)
    // =========================================================================
    static void generateScreen3_GoldSilver(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  लाईव्ह मार्केट अपडेट्स  ★",
            "दररोजचे थेट सोने-चांदी भाव",
            "IBJA अधिकृत २४k, २२k सोने व चांदीचे ताजे दैनिक मार्केट दर",
            new Color(217, 119, 6), new Color(161, 98, 7),
            new Color(30, 18, 4), new Color(115, 60, 8), new Color(42, 16, 4),
            new Color(255, 215, 0, 60)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Gold Silver Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderGoldSilverAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 130, 330, 110,
            "🪙 २४k व २२k सोने भाव", "प्रति १० ग्रॅम अधिकृत मार्केट दर", "लाईव्ह अपडेट",
            new Color(234, 179, 8), new Color(180, 83, 9));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "🥈 शुद्ध चांदीचे दर", "प्रति १ किलो शुद्ध चांदीचा भाव", "दररोज ताजे",
            new Color(148, 163, 184), new Color(71, 85, 105));

        g2.dispose();
        saveImage(img, "playstore_3_gold_silver.png");
    }

    // =========================================================================
    // SCREENSHOT 4: सर्व सण, उत्सव व सुट्ट्या (Festivals & Govt Holidays)
    // =========================================================================
    static void generateScreen4_Festivals(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  सर्व सण, उत्सव व सुट्ट्या  ★",
            "सण, उत्सव व शासकीय सुट्ट्या",
            "गुढीपाडवा, दिवाळी, गणेशोत्सव, जयंत्या व सरकारी सुट्ट्यांची यादी",
            new Color(225, 29, 72), new Color(159, 18, 57),
            new Color(25, 6, 20), new Color(115, 15, 45), new Color(42, 4, 15),
            new Color(255, 70, 90, 50)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Festivals Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderFestivalsAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 130, 330, 110,
            "🚩 सर्व मराठी सण-उत्सव", "प्रत्येक सणाची तारीख व माहिती", "संपूर्ण यादी",
            new Color(244, 63, 94), new Color(190, 18, 60));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "🏖️ शासकीय सुट्ट्या", "बँक व सरकारी सुट्ट्यांचे कॅलेंडर", "अधिकृत यादी",
            new Color(14, 165, 233), new Color(2, 132, 199));

        g2.dispose();
        saveImage(img, "playstore_4_festivals_holidays.png");
    }

    // =========================================================================
    // SCREENSHOT 5: संकष्टी चतुर्थी व चंद्रोदय (Sankashti Chaturthi)
    // =========================================================================
    static void generateScreen5_Sankashti(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  संकष्टी व अंगारकी विशेष  ★",
            "संकष्टी चतुर्थी व चंद्रोदय वेळ",
            "प्रत्येक महिन्यातील संकष्टी, उपवास व अचूक चंद्रोदय वेळ",
            new Color(234, 88, 12), new Color(180, 83, 9),
            new Color(26, 12, 12), new Color(110, 35, 12), new Color(40, 10, 6),
            new Color(255, 160, 20, 55)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Render Chaturthi Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        if (cachedChaturthi != null) {
            sg.drawImage(cachedChaturthi, 0, 0, screen.getWidth(), screen.getHeight(),
                         0, 50, cachedChaturthi.getWidth(), cachedChaturthi.getHeight() - 80, null);
        } else {
            renderChaturthiAppUI(sg, screen.getWidth(), screen.getHeight());
        }
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 120, 330, 110,
            "🌙 चंद्रोदय अचूक वेळ", "तुमच्या शहरानुसार चंद्रोदयाची वेळ", "शहरनिहाय",
            new Color(245, 158, 11), new Color(194, 65, 12));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "🌺 अंगारकी व संकष्टी", "श्री गणेश उपासना व उपवास नियम", "पुण्यकारक",
            new Color(220, 38, 38), new Color(153, 27, 27));

        g2.dispose();
        saveImage(img, "playstore_5_sankashti_chaturthi.png");
    }

    // =========================================================================
    // SCREENSHOT 6: शुभ विवाह व गृहप्रवेश मुहूर्त (Muhurat Screen)
    // =========================================================================
    static void generateScreen6_Muhurat(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  शुभ मुहूर्त व योग  ★",
            "विवाह, वास्तु व शुभ मुहूर्त",
            "लग्न, गृहप्रवेश, वाहन खरेदी मुहूर्त व दैनिक शुभ चौघडिया",
            new Color(13, 148, 136), new Color(15, 118, 110),
            new Color(10, 24, 26), new Color(18, 85, 80), new Color(6, 32, 28),
            new Color(20, 184, 166, 50)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Muhurat Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderMuhuratAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 130, 330, 110,
            "💍 शुभ विवाह मुहूर्त", "शास्त्रोक्त तिथी, नक्षत्र व शुभ वेळ", "२०२६-२७ मुहूर्त",
            new Color(16, 185, 129), new Color(13, 148, 136));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "🏡 वास्तु व खरेदी मुहूर्त", "गृहप्रवेश, नामकरण व वाहन खरेदी", "मंगल कार्ये",
            new Color(217, 119, 6), new Color(161, 98, 7));

        g2.dispose();
        saveImage(img, "playstore_6_vivah_muhurat.png");
    }

    // =========================================================================
    // SCREENSHOT 7: दैनिक व वार्षिक राशीभविष्य (Rashi Bhavishya)
    // =========================================================================
    static void generateScreen7_RashiBhavishya(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  सर्व १२ राशींचे भविष्य  ★",
            "दैनिक व वार्षिक राशीभविष्य",
            "मेष ते मीन - सर्व १२ राशींचे सविस्तर भविष्य, शुभ रंग व अंक",
            new Color(147, 51, 234), new Color(107, 33, 168),
            new Color(22, 10, 38), new Color(85, 20, 115), new Color(28, 6, 45),
            new Color(168, 85, 247, 50)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Rashi Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderRashiAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 130, 330, 110,
            "♈ १२ राशींचे सविस्तर फळ", "नोकरी, व्यवसाय, आरोग्य व आर्थिक भविष्य", "दैनिक व वार्षिक",
            new Color(168, 85, 247), new Color(126, 34, 206));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "🍀 लकी नंबर व रंग", "प्रत्येक राशीसाठी शुभ अंक व शुभ वार", "भाग्यकारक",
            new Color(234, 179, 8), new Color(180, 83, 9));

        g2.dispose();
        saveImage(img, "playstore_7_rashi_bhavishya.png");
    }

    // =========================================================================
    // SCREENSHOT 8: आरती संग्रह व स्तोत्रे (Aarti Sangrah & Devotional)
    // =========================================================================
    static void generateScreen8_AartiSangrah(int w, int h) throws Exception {
        BufferedImage img = createBase(w, h,
            "★  भक्ती व स्तोत्र संग्रह  ★",
            "आरती संग्रह, स्तोत्रे व देवपूजा",
            "गणपती, शंकर, देवी आरती, हनुमान चालीसा व दैनिक प्रार्थना",
            new Color(234, 88, 12), new Color(194, 65, 12),
            new Color(32, 14, 8), new Color(115, 48, 12), new Color(42, 14, 4),
            new Color(251, 146, 60, 50)
        );
        Graphics2D g2 = img.createGraphics();
        setRenderHints(g2);

        int pw = 720, ph = 1420;
        int px = (w - pw) / 2, py = 415;

        // Custom rendered in-app Aarti Screen
        BufferedImage screen = new BufferedImage(pw - 36, ph - 36, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = screen.createGraphics();
        setRenderHints(sg);
        renderAartiAppUI(sg, screen.getWidth(), screen.getHeight());
        sg.dispose();

        drawPhoneMockup(g2, px, py, pw, ph, screen);

        // Popout Highlights
        drawPopoutCard(g2, px - 35, py + 130, 330, 110,
            "🪔 संपूर्ण आरती संग्रह", "सुखकर्ता दुःखहर्ता, दुर्गे दुर्घट भारी", "सर्व प्रमुख आरत्या",
            new Color(249, 115, 22), new Color(194, 65, 12));

        drawPopoutCard(g2, px + pw - 295, py + ph - 250, 330, 110,
            "⚡ १००% ऑफलाइन वाचन", "इंटरनेटशिवाय कुठेही भक्तीपाठ करा", "सुलभ वाचन",
            new Color(16, 185, 129), new Color(5, 150, 105));

        g2.dispose();
        saveImage(img, "playstore_8_aarti_sangrah.png");
    }

    // =========================================================================
    // IN-APP SCREENS RENDERERS (Custom Distinct Screens)
    // =========================================================================

    // 1. Panchang Detail Screen
    static void renderPanchangDetailAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(248, 249, 250));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "दैनिक पंचांग", "शुक्रवार, १ जानेवारी २०२६");

        int y = 140;

        // Big Sunrise Sunset Dual Card
        drawSunriseCard(g, 24, y, w - 48, 140);
        y += 160;

        // Tithi Card
        drawPanchangRowCard(g, 24, y, w - 48, 95, "तिथी", "शुक्ल पक्ष प्रतिपदा (सायं. ५:४० पर्यंत)", "चंद्रोदय: सकाळी ६:४५ • चंद्रास्त: सायं. ६:१२", new Color(128, 0, 0));
        y += 110;

        // Nakshatra Card
        drawPanchangRowCard(g, 24, y, w - 48, 95, "नक्षत्र", "उत्तराषाढा (रात्री ८:२२ पर्यंत)", "त्यानंतर श्रवण नक्षत्र सुरू होईल", new Color(13, 148, 136));
        y += 110;

        // Yoga & Karana Card
        drawPanchangRowCard(g, 24, y, w - 48, 95, "योग व करण", "हर्षण योग (दुपारी २:१५ पर्यंत) • बव करण", "सर्व धार्मिक कार्यासाठी उत्तम", new Color(217, 119, 6));
        y += 110;

        // Rahukaal Warning Box (Red)
        g.setColor(new Color(254, 242, 242));
        g.fillRoundRect(24, y, w - 48, 110, 18, 18);
        g.setColor(new Color(239, 68, 68));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(24, y, w - 48, 110, 18, 18);

        g.setColor(new Color(185, 28, 28));
        g.setFont(new Font(marathiFont, Font.BOLD, 22));
        g.drawString("⚠️ दैनिक राहुकाळ (टाळावयाची वेळ)", 44, y + 38);

        g.setColor(new Color(127, 29, 29));
        g.setFont(new Font(marathiFont, Font.BOLD, 28));
        g.drawString("सकाळी १०:३० ते दुपारी १२:००", 44, y + 80);
        y += 130;

        // Shubh Choghadiya Pill Row
        g.setColor(new Color(255, 255, 255));
        g.fillRoundRect(24, y, w - 48, 140, 20, 20);
        g.setColor(new Color(226, 232, 240));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(24, y, w - 48, 140, 20, 20);

        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font(marathiFont, Font.BOLD, 22));
        g.drawString("✨ शुभ चोघडिया (दिवसा)", 44, y + 36);

        String[][] chog = {{"अमृत", "०७:१५ - ०८:४५", "#10B981"}, {"शुभ", "०९:४५ - ११:००", "#059669"}, {"लाभ", "१४:०० - १५:३०", "#3B82F6"}};
        int cx = 44;
        for (String[] c : chog) {
            g.setColor(new Color(241, 245, 249));
            g.fillRoundRect(cx, y + 54, 180, 64, 14, 14);
            g.setColor(Color.decode(c[2]));
            g.setFont(new Font(marathiFont, Font.BOLD, 20));
            g.drawString(c[0], cx + 16, y + 82);
            g.setColor(new Color(71, 85, 105));
            g.setFont(new Font(marathiFont, Font.PLAIN, 15));
            g.drawString(c[1], cx + 16, y + 106);
            cx += 200;
        }
    }

    // 2. Gold Silver Screen
    static void renderGoldSilverAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(250, 248, 245));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "थेट सोने-चांदी भाव", "IBJA अधिकृत ताजे मार्केट दर");

        int y = 140;

        // City Tabs Bar
        String[] cities = {"मुंबई", "पुणे", "नागपूर", "नाशिक", "कोल्हापूर"};
        int tx = 24;
        for (int i = 0; i < cities.length; i++) {
            boolean active = (i == 1); // Pune active
            g.setColor(active ? new Color(180, 83, 9) : new Color(255, 255, 255));
            g.fillRoundRect(tx, y, 115, 42, 14, 14);
            if (!active) {
                g.setColor(new Color(226, 232, 240));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(tx, y, 115, 42, 14, 14);
            }
            g.setColor(active ? Color.WHITE : new Color(71, 85, 105));
            g.setFont(new Font(marathiFont, Font.BOLD, 18));
            g.drawString(cities[i], tx + 24, y + 27);
            tx += 128;
        }
        y += 65;

        // Gold 24K Grand Card
        drawPreciousMetalCard(g, 24, y, w - 48, 175,
            "२४ कॅरेट शुद्ध सोने (९९९)", "₹ ७८,४५०", "प्रति १० ग्रॅम", "+ ₹ ३५० (०.४५%) आज वाढ",
            new Color(254, 249, 195), new Color(234, 179, 8), new Color(180, 83, 9), "🪙");
        y += 195;

        // Gold 22K Grand Card
        drawPreciousMetalCard(g, 24, y, w - 48, 175,
            "२२ कॅरेट दागिने सोने (९१६)", "₹ ७१,९००", "प्रति १० ग्रॅम", "+ ₹ ३२० (०.४२%) आज वाढ",
            new Color(254, 243, 199), new Color(245, 158, 11), new Color(194, 65, 12), "💍");
        y += 195;

        // Silver Grand Card
        drawPreciousMetalCard(g, 24, y, w - 48, 175,
            "शुद्ध चांदी (९९९)", "₹ ९२,५००", "प्रति १ किलोग्राम", "+ ₹ ५०० (०.५४%) आज वाढ",
            new Color(241, 245, 249), new Color(148, 163, 184), new Color(51, 65, 85), "🥈");
        y += 195;

        // Verification Trust Card
        g.setColor(new Color(236, 253, 245));
        g.fillRoundRect(24, y, w - 48, 80, 16, 16);
        g.setColor(new Color(16, 185, 129));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(24, y, w - 48, 80, 16, 16);

        g.setFont(new Font(marathiFont, Font.BOLD, 20));
        g.drawString("✓  IBJA (India Bullion Jewellers Assoc.) प्रमाणित दर", 48, y + 46);
    }

    // 3. Festivals & Holidays Screen
    static void renderFestivalsAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(248, 249, 250));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "सण, उत्सव व सुट्ट्या", "वर्ष २०२६ मधील प्रमुख सण");

        int y = 140;

        String[][] fests = {
            {"१९ मार्च", "गुढीपाडवा (मराठी नववर्ष)", "चैत्र शुद्ध प्रतिपदा • शके १९४८ प्रारंभ", "🚩", "#DC2626"},
            {"२७ मार्च", "श्री रामनवमी", "दुपारी १२ वाजता जन्मोत्सव सोहळा", "🏹", "#EA580C"},
            {"११ एप्रिल", "डॉ. बाबासाहेब आंबेडकर जयंती", "शासकीय सार्वजनिक सुट्टी", "⚖️", "#2563EB"},
            {"१ मे", "महाराष्ट्र दिन व कामगार दिन", "सार्वजनिक सुट्टी • ध्वजारोहण", "🌺", "#D97706"},
            {"२८ ऑगस्ट", "गणेश चतुर्थी (श्री गणेशोत्सव)", "१० दिवसांचा भव्य गणेशोत्सव", "🐘", "#B91C1C"},
            {"२० ऑक्टोबर", "दसरा (विजयादशमी)", "शस्त्रपूजा व सीमोल्लंघन", "🏹", "#D97706"},
            {"८ नोव्हेंबर", "दिवाळी (लक्ष्मीपूजन)", "दीपावली महापर्व", "🪔", "#DC2626"}
        };

        for (String[] f : fests) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(24, y, w - 48, 100, 18, 18);
            g.setColor(new Color(226, 232, 240));
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(24, y, w - 48, 100, 18, 18);

            // Left Date Badge
            g.setColor(Color.decode(f[4]));
            g.fillRoundRect(38, y + 16, 95, 68, 14, 14);
            g.setColor(Color.WHITE);
            g.setFont(new Font(marathiFont, Font.BOLD, 18));
            g.drawString(f[0], 48, y + 54);

            // Text
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font(marathiFont, Font.BOLD, 22));
            g.drawString(f[1], 150, y + 42);

            g.setColor(new Color(100, 116, 139));
            g.setFont(new Font(marathiFont, Font.PLAIN, 16));
            g.drawString(f[2], 150, y + 74);

            y += 115;
        }
    }

    // 4. Chaturthi Screen Fallback
    static void renderChaturthiAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(254, 249, 245));
        g.fillRect(0, 0, w, h);
        drawInAppHeader(g, w, "संकष्टी चतुर्थी व चंद्रोदय", "वर्ष २०२६ संकष्टी वेळा");
        // Simple placeholder
    }

    // 5. Muhurat Screen
    static void renderMuhuratAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(248, 250, 252));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "शुभ मुहूर्त २०२६", "विवाह, वास्तु व शुभ दिवस");

        int y = 140;

        String[][] muhurats = {
            {"२६ जाने", "शुभ विवाह मुहूर्त", "मघा नक्षत्र • सायं. ०५:२५ ते ०७:४०", "💍", "उत्तम मुहूर्त"},
            {"१४ फेब्रु", "गृहप्रवेश / वास्तु मुहूर्त", "रोहिणी नक्षत्र • सकाळी ०८:३० ते ११:१५", "🏡", "अतिउत्तम"},
            {"५ मार्च", "वाहन व सोने खरेदी", "पुष्य नक्षत्र • दिवसभर शुभ योग", "🚗", "शुभ योग"},
            {"२० एप्रिल", "नामकरण व बारसे", "हस्त नक्षत्र • दु. १२:०० ते ०३:१५", "👶", "शुभ मुहूर्त"},
            {"२ मे", "शुभ विवाह मुहूर्त", "अनुराधा नक्षत्र • सायं. ०६:१० ते ०९:२०", "💍", "उत्तम मुहूर्त"},
            {"२५ मे", "उद्योग व दुकान प्रारंभ", "उत्तराषाढा • सकाळी ०९:१५ ते ११:००", "🏢", "अतिउत्तम"}
        };

        for (String[] m : muhurats) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(24, y, w - 48, 110, 18, 18);
            g.setColor(new Color(226, 232, 240));
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(24, y, w - 48, 110, 18, 18);

            // Left Date Pill
            g.setColor(new Color(13, 148, 136));
            g.fillRoundRect(38, y + 18, 90, 74, 14, 14);
            g.setColor(Color.WHITE);
            g.setFont(new Font(marathiFont, Font.BOLD, 19));
            g.drawString(m[0], 48, y + 58);

            // Details
            g.setColor(new Color(15, 23, 42));
            g.setFont(new Font(marathiFont, Font.BOLD, 22));
            g.drawString(m[1], 148, y + 44);

            g.setColor(new Color(71, 85, 105));
            g.setFont(new Font(marathiFont, Font.PLAIN, 16));
            g.drawString(m[2], 148, y + 78);

            // Right Tag
            g.setColor(new Color(236, 253, 245));
            g.fillRoundRect(w - 170, y + 36, 120, 36, 12, 12);
            g.setColor(new Color(16, 185, 129));
            g.setFont(new Font(marathiFont, Font.BOLD, 15));
            g.drawString(m[4], w - 152, y + 60);

            y += 126;
        }
    }

    // 6. Rashi Bhavishya Screen
    static void renderRashiAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(248, 249, 252));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "दैनिक व वार्षिक राशीभविष्य", "सर्व १२ राशींचे सविस्तर फळ");

        int y = 140;

        // 12 Rashi Grid Pills (Top selection bar)
        String[] rashis = {"मेष ♈", "वृषभ ♉", "मिथुन ♊", "कर्क ♋", "सिंह ♌", "कन्या ♍"};
        int rx = 24;
        for (int i = 0; i < rashis.length; i++) {
            boolean active = (i == 0); // Mesh active
            g.setColor(active ? new Color(147, 51, 234) : Color.WHITE);
            g.fillRoundRect(rx, y, 98, 44, 14, 14);
            if (!active) {
                g.setColor(new Color(226, 232, 240));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(rx, y, 98, 44, 14, 14);
            }
            g.setColor(active ? Color.WHITE : new Color(71, 85, 105));
            g.setFont(new Font(marathiFont, Font.BOLD, 17));
            g.drawString(rashis[i], rx + 16, y + 28);
            rx += 108;
        }
        y += 68;

        // Big Detailed Horoscope Card for Mesh
        g.setColor(Color.WHITE);
        g.fillRoundRect(24, y, w - 48, 380, 24, 24);
        g.setColor(new Color(233, 213, 255));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(24, y, w - 48, 380, 24, 24);

        // Header inside card
        g.setColor(new Color(107, 33, 168));
        g.setFont(new Font(marathiFont, Font.BOLD, 30));
        g.drawString("♈  मेष राशी - आजचे भविष्य", 48, y + 54);

        g.setColor(new Color(51, 65, 85));
        g.setFont(new Font(marathiFont, Font.PLAIN, 18));
        g.drawString("आजचा दिवस तुमच्यासाठी अत्यंत प्रगतीचा व आनंदाचा ठरेल.", 48, y + 100);
        g.drawString("व्यापार आणि व्यवसायात नवीन आर्थिक संधी मिळतील.", 48, y + 130);
        g.drawString("कुटुंबात आनंदी वातावरण राहील व आरोग्याची उत्तम साथ लाभेल.", 48, y + 160);

        // Stats Badges Row
        int by = y + 200;
        drawStatBadge(g, 48, by, 175, 75, "शुभ रंग", "लाल व भगवा", "#EF4444");
        drawStatBadge(g, 240, by, 175, 75, "शुभ अंक", "९ आणि १", "#3B82F6");
        drawStatBadge(g, 430, by, 175, 75, "अनुकूल दिशा", "पूर्व दिशा", "#10B981");

        // Rating bar
        g.setColor(new Color(243, 232, 255));
        g.fillRoundRect(48, y + 300, w - 144, 50, 16, 16);
        g.setColor(new Color(126, 34, 206));
        g.setFont(new Font(marathiFont, Font.BOLD, 20));
        g.drawString("🌟 आजची अनुकूलता: ८५% (अतिशय उत्तम दिवस)", 70, y + 332);

        y += 410;

        // Next Rashi Previews
        drawMiniRashiPreview(g, 24, y, w - 48, 95, "♉  वृषभ राशी", "आर्थिक लाभ होण्याची शक्यता, कौटुंबिक सौख्य लाभेल.");
        y += 115;
        drawMiniRashiPreview(g, 24, y, w - 48, 95, "♊  मिथुन राशी", "नवीन काम सुरू करण्यासाठी आजचा दिवस अनुकूल आहे.");
    }

    // 7. Aarti Sangrah Screen
    static void renderAartiAppUI(Graphics2D g, int w, int h) {
        g.setColor(new Color(254, 249, 245));
        g.fillRect(0, 0, w, h);

        drawInAppHeader(g, w, "आरती संग्रह व स्तोत्रे", "दैनिक भक्ती व नित्यपाठ");

        int y = 140;

        String[][] aartis = {
            {"🪔", "श्री गणपतीची आरती", "सुखकर्ता दुःखहर्ता वार्ता विघ्नाची...", "नित्यपाठ"},
            {"🔔", "श्री शंकराची आरती", "लवथवती विक्राळा ब्रह्मांडी माळा...", "सोमवार विशेष"},
            {"🌺", "श्री देवीची आरती", "दुर्गे दुर्घट भारी तुजविण संसारी...", "नवरात्र विशेष"},
            {"🚩", "श्री मारुतीची आरती / स्तोत्र", "सत्राणे उड्डाणे हुंकार वदनी...", "शनिवार विशेष"},
            {"🌸", "श्री महालक्ष्मी आरती", "जय देवी जय देवी जय महालक्ष्मी...", "शुक्रवार विशेष"},
            {"📖", "हनुमान चालीसा (मराठी अर्थासहित)", "जय हनुमान ज्ञान गुन सागर...", "दैनिक स्तोत्र"}
        };

        for (String[] a : aartis) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(24, y, w - 48, 105, 18, 18);
            g.setColor(new Color(254, 215, 170));
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(24, y, w - 48, 105, 18, 18);

            // Icon
            g.setColor(new Color(255, 237, 213));
            g.fillRoundRect(40, y + 18, 70, 70, 16, 16);
            g.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
            g.setColor(Color.DARK_GRAY);
            g.drawString(a[0], 55, y + 62);

            // Text
            g.setColor(new Color(124, 45, 18));
            g.setFont(new Font(marathiFont, Font.BOLD, 22));
            g.drawString(a[1], 130, y + 42);

            g.setColor(new Color(120, 113, 108));
            g.setFont(new Font(marathiFont, Font.PLAIN, 16));
            g.drawString(a[2], 130, y + 74);

            // Right Tag
            g.setColor(new Color(255, 247, 237));
            g.fillRoundRect(w - 170, y + 36, 120, 34, 12, 12);
            g.setColor(new Color(234, 88, 12));
            g.setFont(new Font(marathiFont, Font.BOLD, 15));
            g.drawString(a[3], w - 156, y + 59);

            y += 120;
        }
    }

    // =========================================================================
    // HELPER UI COMPONENTS
    // =========================================================================

    static void drawInAppHeader(Graphics2D g, int w, String title, String subtitle) {
        // App top bar
        g.setColor(new Color(128, 0, 0));
        g.fillRect(0, 0, w, 115);

        // Status bar icons (time 9:41)
        g.setColor(new Color(255, 255, 255, 200));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("९:४१", 28, 26);
        g.drawString("●●●●  WiFi  100%", w - 140, 26);

        // Title
        g.setColor(new Color(255, 225, 120));
        g.setFont(new Font(marathiFont, Font.BOLD, 28));
        g.drawString(title, 28, 68);

        // Subtitle
        g.setColor(new Color(255, 255, 255, 220));
        g.setFont(new Font(marathiFont, Font.PLAIN, 16));
        g.drawString(subtitle, 28, 98);
    }

    static void drawSunriseCard(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(new Color(226, 232, 240));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 20, 20);

        // Left Sunrise
        g.setColor(new Color(254, 243, 199));
        g.fillRoundRect(x + 20, y + 20, (w / 2) - 30, h - 40, 16, 16);
        g.setColor(new Color(180, 83, 9));
        g.setFont(new Font(marathiFont, Font.BOLD, 20));
        g.drawString("🌅 सूर्योदय", x + 38, y + 54);
        g.setFont(new Font(marathiFont, Font.BOLD, 28));
        g.drawString("सकाळी ०७:०५", x + 38, y + 92);

        // Right Sunset
        int rx = x + (w / 2) + 10;
        g.setColor(new Color(255, 237, 213));
        g.fillRoundRect(rx, y + 20, (w / 2) - 30, h - 40, 16, 16);
        g.setColor(new Color(194, 65, 12));
        g.setFont(new Font(marathiFont, Font.BOLD, 20));
        g.drawString("🌇 सूर्यास्त", rx + 18, y + 54);
        g.setFont(new Font(marathiFont, Font.BOLD, 28));
        g.drawString("सायं. ०६:१२", rx + 18, y + 92);
    }

    static void drawPanchangRowCard(Graphics2D g, int x, int y, int w, int h, String label, String val1, String val2, Color themeColor) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setColor(new Color(226, 232, 240));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w, h, 18, 18);

        // Left accent pill
        g.setColor(themeColor);
        g.fillRoundRect(x + 16, y + 16, 6, h - 32, 3, 3);

        g.setFont(new Font(marathiFont, Font.BOLD, 17));
        g.setColor(themeColor);
        g.drawString(label, x + 34, y + 36);

        g.setFont(new Font(marathiFont, Font.BOLD, 21));
        g.setColor(new Color(15, 23, 42));
        g.drawString(val1, x + 34, y + 62);

        g.setFont(new Font(marathiFont, Font.PLAIN, 15));
        g.setColor(new Color(100, 116, 139));
        g.drawString(val2, x + 34, y + 84);
    }

    static void drawPreciousMetalCard(Graphics2D g, int x, int y, int w, int h, String title, String price, String unit, String change, Color bg, Color border, Color textC, String emoji) {
        g.setColor(bg);
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(border);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, w, h, 20, 20);

        g.setFont(new Font(marathiFont, Font.BOLD, 24));
        g.setColor(textC);
        g.drawString(title, x + 24, y + 42);

        g.setFont(new Font("SansSerif", Font.BOLD, 46));
        g.setColor(new Color(15, 23, 42));
        g.drawString(price, x + 24, y + 104);

        g.setFont(new Font(marathiFont, Font.BOLD, 20));
        g.setColor(new Color(100, 116, 139));
        g.drawString(unit, x + 24 + g.getFontMetrics().stringWidth(price) + 20, y + 100);

        // Change Pill
        g.setColor(new Color(236, 253, 245));
        g.fillRoundRect(x + 24, y + 124, 260, 36, 12, 12);
        g.setColor(new Color(16, 185, 129));
        g.setFont(new Font(marathiFont, Font.BOLD, 17));
        g.drawString("▲  " + change, x + 38, y + 148);
    }

    static void drawStatBadge(Graphics2D g, int x, int y, int w, int h, String lbl, String val, String col) {
        g.setColor(new Color(248, 250, 252));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(Color.decode(col));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w, h, 14, 14);

        g.setFont(new Font(marathiFont, Font.PLAIN, 15));
        g.setColor(new Color(100, 116, 139));
        g.drawString(lbl, x + 16, y + 28);

        g.setFont(new Font(marathiFont, Font.BOLD, 19));
        g.setColor(Color.decode(col));
        g.drawString(val, x + 16, y + 56);
    }

    static void drawMiniRashiPreview(Graphics2D g, int x, int y, int w, int h, String title, String desc) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setColor(new Color(226, 232, 240));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w, h, 18, 18);

        g.setColor(new Color(107, 33, 168));
        g.setFont(new Font(marathiFont, Font.BOLD, 22));
        g.drawString(title, x + 24, y + 38);

        g.setColor(new Color(71, 85, 105));
        g.setFont(new Font(marathiFont, Font.PLAIN, 16));
        g.drawString(desc, x + 24, y + 70);
    }

    // =========================================================================
    // BASE TEMPLATE & MOCKUP ENGINE
    // =========================================================================

    static BufferedImage createBase(int width, int height, String badge, String title, String sub,
                                   Color p1, Color p2, Color bg1, Color bg2, Color bg3, Color glow) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        setRenderHints(g2);

        // 3-stop background gradient
        Point2D s = new Point2D.Float(width / 2f, 0);
        Point2D e = new Point2D.Float(width / 2f, height);
        LinearGradientPaint bg = new LinearGradientPaint(s, e, new float[]{0f, 0.45f, 1f}, new Color[]{bg1, bg2, bg3});
        g2.setPaint(bg);
        g2.fillRect(0, 0, width, height);

        // Center Radial Glow
        Point2D cg = new Point2D.Float(width / 2f, 950f);
        RadialGradientPaint rg = new RadialGradientPaint(cg, 850f, new float[]{0f, 0.55f, 1f},
            new Color[]{glow, new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 10), new Color(0, 0, 0, 0)});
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

        // Top Feature Badge
        int curY = 65;
        g2.setFont(new Font(marathiFont, Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int bw = fm.stringWidth(badge) + 54;
        int bx = (width - bw) / 2;

        g2.setPaint(new GradientPaint(bx, curY, p1, bx + bw, curY, p2));
        g2.fillRoundRect(bx, curY, bw, 46, 23, 23);
        g2.setColor(new Color(255, 215, 0, 220));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(bx, curY, bw, 46, 23, 23);
        g2.setColor(Color.WHITE);
        g2.drawString(badge, bx + 27, curY + 31);

        curY += 72;

        // Title
        g2.setFont(new Font(marathiFont, Font.BOLD, 52));
        int tw = g2.getFontMetrics().stringWidth(title);
        int tx = (width - tw) / 2;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(title, tx + 4, curY + 54);

        g2.setPaint(new GradientPaint(tx, curY, new Color(255, 250, 215), tx, curY + 60, new Color(255, 205, 55)));
        g2.drawString(title, tx, curY + 50);

        curY += 72;

        // Subtitle
        g2.setFont(new Font(marathiFont, Font.BOLD, 24));
        int sw = g2.getFontMetrics().stringWidth(sub);
        int sx = (width - sw) / 2;
        g2.setColor(new Color(0, 0, 0, 140));
        g2.drawString(sub, sx + 2, curY + 28);
        g2.setColor(new Color(254, 243, 199, 240));
        g2.drawString(sub, sx, curY + 26);

        curY += 50;

        // Center Gold Accent
        g2.setColor(new Color(255, 215, 0, 160));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(width / 2 - 90, curY, width / 2 + 90, curY);
        g2.fillOval(width / 2 - 4, curY - 4, 8, 8);

        g2.dispose();
        return image;
    }

    static void drawPhoneMockup(Graphics2D g2, int x, int y, int w, int h, BufferedImage screen) {
        // Drop Shadows
        for (int i = 24; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 6));
            g2.fillRoundRect(x - i + 12, y - i + 20, w + (i * 2), h + (i * 2), 64, 64);
        }

        // Phone Rim (Gold / Titanium)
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
        g2.drawImage(screen, sx, sy, sw, sh, null);

        // Diagonal Glass Sheen
        g2.setPaint(new GradientPaint(sx, sy, new Color(255, 255, 255, 45), sx + sw, sy + (sh / 2), new Color(255, 255, 255, 0)));
        GeneralPath gloss = new GeneralPath();
        gloss.moveTo(sx, sy);
        gloss.lineTo(sx + sw, sy);
        gloss.lineTo(sx + (sw / 3), sy + sh);
        gloss.lineTo(sx, sy + (sh / 2));
        gloss.closePath();
        g2.fill(gloss);

        g2.setClip(oldClip);

        // Speaker Punch
        int pw = 120, ph = 22;
        g2.setColor(new Color(15, 15, 18));
        g2.fillRoundRect(x + (w - pw) / 2, y + 26, pw, ph, 11, 11);
        g2.setColor(new Color(30, 45, 80));
        g2.fillOval(x + (w - pw) / 2 + pw - 32, y + 30, 14, 14);
    }

    static void drawPopoutCard(Graphics2D g2, int x, int y, int w, int h, String title, String sub, String badge, Color c1, Color c2) {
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

    static void setRenderHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static void drawStar(Graphics2D g2, int cx, int cy, int size, Color c) {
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

    static void drawBorders(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(255, 215, 0, 100));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(20, 20, width - 40, height - 40, 32, 32);

        g2.setColor(new Color(255, 215, 0, 45));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(28, 28, width - 56, height - 56, 24, 24);
    }

    static void saveImage(BufferedImage img, String name) throws Exception {
        File out = new File(artifactDir + name);
        ImageIO.write(img, "png", out);
        System.out.println("Saved: " + out.getAbsolutePath() + " (" + out.length() + " bytes)");
    }
}
