import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GenerateAdBanner {

    public static void main(String[] args) {
        try {
            System.out.println("Generating Vibrant Multi-Color Ultra-Premium Ad Banner (1080x1920)...");

            int width = 1080;
            int height = 1920;

            BufferedImage banner = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = banner.createGraphics();

            // Enable ultra-high quality rendering
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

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

            // ==========================================
            // 1. DYNAMIC MULTI-STAGE FESTIVE GRADIENT BG
            // ==========================================
            // Rich cosmic midnight navy transitioning to royal crimson wine, vibrant sunset amber, and deep velvet
            Point2D start = new Point2D.Float(width / 2f, 0);
            Point2D end = new Point2D.Float(width / 2f, height);
            float[] fractions = {0.0f, 0.22f, 0.50f, 0.75f, 1.0f};
            Color[] colors = {
                new Color(18, 10, 36),   // Deep Royal Midnight Navy
                new Color(78, 8, 28),    // Majestic Maroon Burgundy
                new Color(105, 14, 24),  // Deep Crimson Wine
                new Color(45, 6, 18),    // Rich Mulberry Wine
                new Color(14, 8, 24)     // Deep Velvet Dark
            };
            LinearGradientPaint bgPaint = new LinearGradientPaint(start, end, fractions, colors);
            g2.setPaint(bgPaint);
            g2.fillRect(0, 0, width, height);

            // Center Radiant Glow (Golden Warm Aura)
            Point2D centerGlow = new Point2D.Float(width / 2f, 600f);
            float radius = 700f;
            float[] radFractions = {0.0f, 0.5f, 1.0f};
            Color[] radColors = {
                new Color(255, 140, 20, 45),  // Radiant Golden Orange Core
                new Color(220, 38, 38, 20),   // Crimson Halo
                new Color(0, 0, 0, 0)         // Transparent
            };
            RadialGradientPaint radialGlow = new RadialGradientPaint(centerGlow, radius, radFractions, radColors);
            g2.setPaint(radialGlow);
            g2.fillRect(0, 0, width, height);

            // ==========================================
            // 2. ORNAMENTAL SUNBURST & MANDALA GRAPHICS
            // ==========================================
            // Delicate sun rays radiating from top center
            g2.setColor(new Color(255, 215, 0, 14));
            int rayCenterX = width / 2;
            int rayCenterY = -50;
            for (int angle = 0; angle < 360; angle += 15) {
                double rad1 = Math.toRadians(angle - 4);
                double rad2 = Math.toRadians(angle + 4);
                int rayLen = 1400;
                GeneralPath ray = new GeneralPath();
                ray.moveTo(rayCenterX, rayCenterY);
                ray.lineTo(rayCenterX + rayLen * Math.cos(rad1), rayCenterY + rayLen * Math.sin(rad1));
                ray.lineTo(rayCenterX + rayLen * Math.cos(rad2), rayCenterY + rayLen * Math.sin(rad2));
                ray.closePath();
                g2.fill(ray);
            }

            // Sacred Mandala geometric rings in background behind header
            drawMandalaMotif(g2, width / 2, 220, 260, new Color(255, 200, 80, 25));
            drawMandalaMotif(g2, 260, 800, 320, new Color(255, 180, 60, 18));

            // Floating Golden Sparkles / Stars
            int[][] stars = {
                {100, 150, 16}, {980, 180, 20}, {920, 380, 14}, {80, 480, 18},
                {520, 80, 22}, {1000, 720, 15}, {80, 920, 16}, {990, 1280, 20},
                {70, 1400, 18}, {960, 1520, 16}, {120, 1820, 22}, {980, 1840, 18}
            };
            for (int[] s : stars) {
                drawShiningStar(g2, s[0], s[1], s[2], new Color(255, 230, 130, 180));
            }

            // Outer Dual Border with Ornamental Corner Brackets
            drawFestiveBorders(g2, width, height);

            // ==========================================
            // 3. LOAD ASSETS
            // ==========================================
            String artifactDir = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\";
            BufferedImage logo = null;
            BufferedImage screenshot = null;
            BufferedImage qrCode = null;

            try { logo = ImageIO.read(new File(artifactDir + "new_festive_logo.png")); } catch (Exception e) {}
            try { screenshot = ImageIO.read(new File(artifactDir + "version_37_pages_sync.png")); } catch (Exception e) {}
            try { qrCode = ImageIO.read(new File(artifactDir + "playstore_qr.png")); } catch (Exception e) {}

            int curY = 65;

            // ==========================================
            // 4. TOP RIBBON / AUSPICIOUS HEADER
            // ==========================================
            String topMantra = "🚩  ।। श्री गणेशाय नमः ।।  महाराष्ट्राचे अग्रगण्य डिजिटल पंचांग  🚩";
            g2.setFont(new Font(marathiFont, Font.BOLD, 22));
            FontMetrics fmTop = g2.getFontMetrics();
            int topW = fmTop.stringWidth(topMantra) + 60;
            int topH = 46;
            int topX = (width - topW) / 2;

            // Gradient pill for top mantra
            GradientPaint topPillGrad = new GradientPaint(
                topX, curY, new Color(220, 38, 38, 160),
                topX + topW, curY, new Color(234, 88, 12, 160)
            );
            g2.setPaint(topPillGrad);
            g2.fillRoundRect(topX, curY, topW, topH, 23, 23);
            g2.setColor(new Color(255, 215, 0, 200));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(topX, curY, topW, topH, 23, 23);

            g2.setColor(new Color(255, 245, 200));
            g2.drawString(topMantra, topX + 30, curY + 31);

            curY += 68;

            // ==========================================
            // 5. LOGO & BRAND TITLE WITH 3D GOLD GLOW
            // ==========================================
            int logoSize = 136;
            int brandX = 65;

            if (logo != null) {
                // Multi-layer glowing rings for logo
                g2.setColor(new Color(255, 180, 0, 40));
                g2.fillOval(brandX - 12, curY - 6, logoSize + 24, logoSize + 24);
                g2.setColor(new Color(255, 215, 0, 90));
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{8, 6}, 0));
                g2.drawOval(brandX - 8, curY - 2, logoSize + 16, logoSize + 16);

                g2.setColor(new Color(255, 235, 100));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(brandX - 4, curY + 2, logoSize + 8, logoSize + 8);

                g2.drawImage(logo, brandX, curY + 6, logoSize, logoSize, null);
            }

            int titleX = brandX + logoSize + 28;

            // Brand Title Shadow (3D Depth)
            g2.setFont(new Font(marathiFont, Font.BOLD, 54));
            g2.setColor(new Color(0, 0, 0, 160));
            g2.drawString("वेद दिनदर्शिका", titleX + 4, curY + 54);

            // Brand Title Gradient (Bright Gold to Warm Amber)
            GradientPaint goldTextGrad = new GradientPaint(
                titleX, curY, new Color(255, 250, 210),
                titleX, curY + 60, new Color(255, 195, 45)
            );
            g2.setPaint(goldTextGrad);
            g2.drawString("वेद दिनदर्शिका", titleX, curY + 50);

            // Year Banner Pill with vibrant red/saffron tag
            int tagY = curY + 66;
            g2.setFont(new Font(marathiFont, Font.BOLD, 28));
            String yearTag = "२०२६ - २०२७ मराठी पंचांग";
            int yearTagW = g2.getFontMetrics().stringWidth(yearTag) + 32;
            int yearTagH = 40;

            GradientPaint tagGrad = new GradientPaint(
                titleX, tagY, new Color(220, 38, 38),
                titleX + yearTagW, tagY, new Color(185, 28, 28)
            );
            g2.setPaint(tagGrad);
            g2.fillRoundRect(titleX, tagY, yearTagW, yearTagH, 12, 12);
            g2.setColor(new Color(255, 215, 0));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(titleX, tagY, yearTagW, yearTagH, 12, 12);

            g2.setColor(Color.WHITE);
            g2.drawString(yearTag, titleX + 16, tagY + 29);

            // Subtitle punchline
            g2.setColor(new Color(255, 230, 160, 230));
            g2.setFont(new Font(marathiFont, Font.BOLD, 21));
            g2.drawString("अचूक तिथी • शुभ मुहूर्त • सण-उत्सव • थेट सोने भाव", titleX, curY + 138);

            curY += logoSize + 32;

            // ==========================================
            // 6. HERO SECTION: 3D PHONE MOCKUP + 6 VIBRANT CARDS
            // ==========================================
            int phoneW = 390;
            int phoneH = 750;
            int phoneX = 65;
            int phoneY = curY;

            // --- Draw 3D Modern Smartphone Mockup ---
            draw3DPhoneMockup(g2, phoneX, phoneY, phoneW, phoneH, screenshot, marathiFont);

            // --- Draw 6 Vibrant Distinct Color Gradient Feature Cards on Right ---
            int featX = phoneX + phoneW + 32;
            int featW = width - featX - 55;
            int cardH = 106;
            int cardGap = 16;
            int featY = phoneY;

            // Header for Feature section with Glowing Badge
            g2.setColor(new Color(255, 255, 255, 240));
            g2.setFont(new Font(marathiFont, Font.BOLD, 28));
            g2.drawString("इतर ॲप्सपेक्षा 'वेद' का सर्वोत्तम?", featX, featY + 24);

            g2.setColor(new Color(255, 200, 60, 160));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(featX, featY + 36, featX + featW, featY + 36);

            featY += 50;

            // 6 Distinct Vibrant Features with unique gradients & icons
            FeatureCardData[] featureList = new FeatureCardData[]{
                new FeatureCardData(
                    "अचूक पंचांग व तिथी",
                    "सूर्योदय, सूर्यास्त, नक्षत्र, करण, योग व संपूर्ण पंचांग",
                    "📅",
                    new Color(245, 158, 11), new Color(180, 83, 9),    // Vibrant Amber/Gold
                    new Color(254, 243, 199)
                ),
                new FeatureCardData(
                    "थेट सोने-चांदी भाव",
                    "IBJA अधिकृत २४k, २२k सोने व चांदीचे ताजे मार्केट दर",
                    "💰",
                    new Color(217, 119, 6), new Color(161, 98, 7),     // Deep Rich Gold
                    new Color(254, 249, 195)
                ),
                new FeatureCardData(
                    "सण, उत्सव व सुट्ट्या",
                    "सर्व सण, उपवास, जयंत्या आणि शासकीय सुट्ट्यांची यादी",
                    "🚩",
                    new Color(225, 29, 72), new Color(159, 18, 57),    // Festive Crimson Rose
                    new Color(255, 228, 230)
                ),
                new FeatureCardData(
                    "संकष्टी व चंद्रोदय वेळ",
                    "अंगारकी व संकष्टी चतुर्थी, एकादशी व अचूक चंद्रोदय",
                    "🌙",
                    new Color(147, 51, 234), new Color(107, 33, 168),  // Royal Mystic Purple
                    new Color(243, 232, 255)
                ),
                new FeatureCardData(
                    "शुभ मुहूर्त व राहुकाळ",
                    "लग्न, वास्तु, खरेदीचे शुभ मुहूर्त आणि दैनिक राहुकाळ",
                    "⏰",
                    new Color(13, 148, 136), new Color(15, 118, 110),  // Emerald Teal
                    new Color(204, 251, 241)
                ),
                new FeatureCardData(
                    "१००% ऑफलाइन व जाहिरातमुक्त",
                    "इंटरनेट नसले तरीही चालते • विनाकारण पॉप-अप्स नाहीत",
                    "⚡",
                    new Color(2, 132, 199), new Color(3, 105, 161),    // Electric Ocean Blue
                    new Color(224, 242, 254)
                )
            };

            for (int i = 0; i < featureList.length; i++) {
                drawFeatureCard(g2, featX, featY, featW, cardH, featureList[i], marathiFont);
                featY += cardH + cardGap;
            }

            curY = phoneY + phoneH + 35;

            // ==========================================
            // 7. HIGHLIGHT TRUST BANNER (GOLDEN GLASS PILL)
            // ==========================================
            int trustW = width - 110;
            int trustH = 58;
            int trustX = 55;

            // Gradient Glass Pill
            GradientPaint trustGrad = new GradientPaint(
                trustX, curY, new Color(255, 215, 0, 45),
                trustX + trustW, curY, new Color(245, 158, 11, 45)
            );
            g2.setPaint(trustGrad);
            g2.fillRoundRect(trustX, curY, trustW, trustH, 29, 29);

            g2.setColor(new Color(255, 215, 0, 180));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(trustX, curY, trustW, trustH, 29, 29);

            g2.setColor(new Color(255, 245, 190));
            g2.setFont(new Font(marathiFont, Font.BOLD, 22));
            String trustMsg = "✨ ५०,०००+ समाधानी कुटुंबे  •  अतिशय जलद व हलके  •  १००% मोफत व सुरक्षित ✨";
            FontMetrics fmTrust = g2.getFontMetrics();
            g2.drawString(trustMsg, trustX + (trustW - fmTrust.stringWidth(trustMsg)) / 2, curY + 37);

            curY += trustH + 35;

            // ==========================================
            // 8. GRAND CALL TO ACTION & PLAY STORE CARD
            // ==========================================
            int ctaCardW = width - 110;
            int ctaCardH = 345;
            int ctaCardX = 55;
            int ctaCardY = curY;

            // Drop Shadow
            g2.setColor(new Color(0, 0, 0, 120));
            g2.fillRoundRect(ctaCardX + 10, ctaCardY + 12, ctaCardW, ctaCardH, 36, 36);

            // Card Body (Rich White with Subtle Gradient Glow)
            GradientPaint ctaBg = new GradientPaint(
                ctaCardX, ctaCardY, new Color(255, 255, 255),
                ctaCardX + ctaCardW, ctaCardY + ctaCardH, new Color(255, 250, 240)
            );
            g2.setPaint(ctaBg);
            g2.fillRoundRect(ctaCardX, ctaCardY, ctaCardW, ctaCardH, 36, 36);

            // Golden Vibrant Border
            g2.setColor(new Color(234, 179, 8));
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawRoundRect(ctaCardX, ctaCardY, ctaCardW, ctaCardH, 36, 36);

            // Left Section: Modern QR Code Display
            int qrBoxSize = 250;
            int qrX = ctaCardX + 35;
            int qrY = ctaCardY + 30;

            // QR Box Frame with Modern Scanner Brackets
            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(qrX, qrY, qrBoxSize, qrBoxSize + 35, 20, 20);
            g2.setColor(new Color(226, 232, 240));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(qrX, qrY, qrBoxSize, qrBoxSize + 35, 20, 20);

            if (qrCode != null) {
                int qrPad = 14;
                g2.drawImage(qrCode, qrX + qrPad, qrY + qrPad, qrBoxSize - (qrPad * 2), qrBoxSize - (qrPad * 2), null);
            }

            // Futuristic scanner corner brackets in Golden Saffron
            drawScannerCorners(g2, qrX + 8, qrY + 8, qrBoxSize - 16, qrBoxSize - 16, new Color(217, 119, 6));

            g2.setColor(new Color(140, 20, 30));
            g2.setFont(new Font(marathiFont, Font.BOLD, 17));
            String qrLabel = "📷 कॅमेऱ्याने स्कॅन करा";
            FontMetrics fmQr = g2.getFontMetrics();
            g2.drawString(qrLabel, qrX + (qrBoxSize - fmQr.stringWidth(qrLabel)) / 2, qrY + qrBoxSize + 24);

            // Right Section: Action Headlines & Play Store Button
            int ctaRightX = qrX + qrBoxSize + 38;
            int ctaRightW = ctaCardW - (qrBoxSize + 85);

            // Title
            g2.setColor(new Color(140, 15, 25)); // Royal Maroon
            g2.setFont(new Font(marathiFont, Font.BOLD, 40));
            g2.drawString("आत्ताच डाऊनलोड करा!", ctaRightX, ctaCardY + 68);

            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font(marathiFont, Font.BOLD, 24));
            g2.drawString("गुगल प्ले स्टोअरवर मोफत उपलब्ध", ctaRightX, ctaCardY + 108);

            // 5-Star Rating Pill with Golden Badge
            int ratePillY = ctaCardY + 126;
            int ratePillH = 38;
            int ratePillW = 360;
            g2.setColor(new Color(254, 243, 199));
            g2.fillRoundRect(ctaRightX, ratePillY, ratePillW, ratePillH, 19, 19);
            g2.setColor(new Color(245, 158, 11));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(ctaRightX, ratePillY, ratePillW, ratePillH, 19, 19);

            g2.setFont(new Font(marathiFont, Font.BOLD, 19));
            g2.setColor(new Color(146, 64, 14));
            g2.drawString("⭐⭐⭐⭐⭐  ५.० रेटिंग  (टॉप-रेटेड ॲप)", ctaRightX + 22, ratePillY + 26);

            // Big Action Button: Glowing Red-Orange Gradient
            int btnY = ctaCardY + 185;
            int btnH = 68;
            int btnW = ctaRightW - 15;

            // Button shadow
            g2.setColor(new Color(220, 38, 38, 60));
            g2.fillRoundRect(ctaRightX + 4, btnY + 6, btnW, btnH, 20, 20);

            // Button Gradient
            GradientPaint btnGrad = new GradientPaint(
                ctaRightX, btnY, new Color(239, 68, 68),
                ctaRightX + btnW, btnY, new Color(185, 28, 28)
            );
            g2.setPaint(btnGrad);
            g2.fillRoundRect(ctaRightX, btnY, btnW, btnH, 20, 20);

            // Golden border on button
            g2.setColor(new Color(255, 215, 0));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(ctaRightX, btnY, btnW, btnH, 20, 20);

            // Button text with icon
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(marathiFont, Font.BOLD, 26));
            String btnText = "▶  प्ले स्टोअरवरून मोफत मिळवा";
            g2.drawString(btnText, ctaRightX + 28, btnY + 44);

            // Small trust footer under button
            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("play.google.com/store/apps/details?id=com.marathi.vedcalendar", ctaRightX, btnY + 100);

            g2.setFont(new Font(marathiFont, Font.BOLD, 14));
            g2.setColor(new Color(16, 149, 100));
            g2.drawString("✓ सुरक्षित • हलके • सर्व अँड्रॉइड उपकरणांसाठी सुसंगत", ctaRightX + 8, btnY + 124);

            // ==========================================
            // 9. DISPOSE & SAVE
            // ==========================================
            g2.dispose();

            File outFile = new File(artifactDir + "ved_calendar_ad_banner.png");
            ImageIO.write(banner, "png", outFile);
            System.out.println("SUCCESS: Vibrant Multi-Color Ad Banner saved to " + outFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // HELPER: FEATURE CARD DATA
    // ==========================================================
    static class FeatureCardData {
        String title;
        String desc;
        String emoji;
        Color gradStart;
        Color gradEnd;
        Color lightAccent;

        FeatureCardData(String title, String desc, String emoji, Color gradStart, Color gradEnd, Color lightAccent) {
            this.title = title;
            this.desc = desc;
            this.emoji = emoji;
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            this.lightAccent = lightAccent;
        }
    }

    // ==========================================================
    // HELPER: DRAW VIBRANT FEATURE CARD
    // ==========================================================
    private static void drawFeatureCard(Graphics2D g2, int x, int y, int w, int h, FeatureCardData data, String fontName) {
        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRoundRect(x + 4, y + 4, w, h, 20, 20);

        // Glassmorphism body with gradient
        GradientPaint cardGrad = new GradientPaint(
            x, y, new Color(255, 255, 255, 28),
            x + w, y + h, new Color(255, 255, 255, 12)
        );
        g2.setPaint(cardGrad);
        g2.fillRoundRect(x, y, w, h, 20, 20);

        // Glowing Border matching the feature color
        Color borderColor = new Color(data.gradStart.getRed(), data.gradStart.getGreen(), data.gradStart.getBlue(), 140);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawRoundRect(x, y, w, h, 20, 20);

        // Left Icon Pill with Vibrant Gradient
        int iconSize = 62;
        int iconX = x + 18;
        int iconY = y + (h - iconSize) / 2;

        GradientPaint iconGrad = new GradientPaint(
            iconX, iconY, data.gradStart,
            iconX + iconSize, iconY + iconSize, data.gradEnd
        );
        g2.setPaint(iconGrad);
        g2.fillRoundRect(iconX, iconY, iconSize, iconSize, 18, 18);

        // Border on icon pill
        g2.setColor(new Color(255, 255, 255, 160));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(iconX, iconY, iconSize, iconSize, 18, 18);

        // Icon Emoji/Symbol
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        g2.setColor(Color.WHITE);
        FontMetrics fmEmoji = g2.getFontMetrics();
        int emojiX = iconX + (iconSize - fmEmoji.stringWidth(data.emoji)) / 2;
        int emojiY = iconY + (iconSize + fmEmoji.getAscent() - fmEmoji.getDescent()) / 2 - 2;
        g2.drawString(data.emoji, emojiX, emojiY);

        // Text content
        int textX = iconX + iconSize + 18;
        int textW = w - (iconSize + 40);

        // Title
        g2.setFont(new Font(fontName, Font.BOLD, 23));
        g2.setColor(data.lightAccent);
        g2.drawString(data.title, textX, y + 38);

        // Description
        g2.setFont(new Font(fontName, Font.PLAIN, 16));
        g2.setColor(new Color(241, 245, 249, 230));
        g2.drawString(data.desc, textX, y + 72);

        // Tiny Right Tick Badge
        int checkX = x + w - 32;
        int checkY = y + 20;
        g2.setColor(new Color(34, 197, 94, 200));
        g2.fillOval(checkX, checkY, 18, 18);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("✓", checkX + 4, checkY + 14);
    }

    // ==========================================================
    // HELPER: DRAW 3D PHONE MOCKUP WITH GLOSS & BADGES
    // ==========================================================
    private static void draw3DPhoneMockup(Graphics2D g2, int x, int y, int w, int h, BufferedImage screenshot, String fontName) {
        // Outer Shadow for 3D Floating Effect
        for (int i = 18; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fillRoundRect(x - i + 10, y - i + 16, w + (i * 2), h + (i * 2), 52, 52);
        }

        // Phone Outer Rim (Titanium / Gold Edge)
        GradientPaint rimGrad = new GradientPaint(
            x, y, new Color(255, 215, 0),
            x + w, y + h, new Color(180, 120, 20)
        );
        g2.setPaint(rimGrad);
        g2.fillRoundRect(x, y, w, h, 46, 46);

        // Phone Inner Bezel (Sleek Dark Obsidian)
        int bezel = 8;
        g2.setColor(new Color(20, 20, 24));
        g2.fillRoundRect(x + bezel, y + bezel, w - (bezel * 2), h - (bezel * 2), 40, 40);

        // Screen Area
        int scrPad = 14;
        int scrX = x + scrPad;
        int scrY = y + scrPad;
        int scrW = w - (scrPad * 2);
        int scrH = h - (scrPad * 2);

        if (screenshot != null) {
            Shape oldClip = g2.getClip();
            RoundRectangle2D screenShape = new RoundRectangle2D.Float(scrX, scrY, scrW, scrH, 32, 32);
            g2.setClip(screenShape);

            // Draw Screenshot with focus on calendar content
            int sw = screenshot.getWidth();
            int sh = screenshot.getHeight();
            g2.drawImage(screenshot, scrX, scrY, scrX + scrW, scrY + scrH, 0, 100, sw, sh - 120, null);

            // Diagonal Gloss / Glass Sheen Reflection
            GradientPaint glossGrad = new GradientPaint(
                scrX, scrY, new Color(255, 255, 255, 60),
                scrX + scrW, scrY + (scrH / 2), new Color(255, 255, 255, 0)
            );
            g2.setPaint(glossGrad);
            GeneralPath gloss = new GeneralPath();
            gloss.moveTo(scrX, scrY);
            gloss.lineTo(scrX + scrW, scrY);
            gloss.lineTo(scrX + (scrW / 3), scrY + scrH);
            gloss.lineTo(scrX, scrY + (scrH / 2));
            gloss.closePath();
            g2.fill(gloss);

            g2.setClip(oldClip);
        }

        // Top Speaker / Camera Punch-hole
        int punchW = 90;
        int punchH = 18;
        int punchX = x + (w - punchW) / 2;
        int punchY = y + 18;
        g2.setColor(new Color(15, 15, 18));
        g2.fillRoundRect(punchX, punchY, punchW, punchH, 9, 9);

        // Camera lens dot
        g2.setColor(new Color(30, 40, 70));
        g2.fillOval(punchX + punchW - 24, punchY + 3, 12, 12);

        // Floating Badge 1 (Top-Left of Phone): "🔥 २०२६-२०२७"
        int badge1W = 160;
        int badge1H = 38;
        int badge1X = x - 20;
        int badge1Y = y + 60;
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRoundRect(badge1X + 4, badge1Y + 4, badge1W, badge1H, 19, 19);

        GradientPaint b1Grad = new GradientPaint(
            badge1X, badge1Y, new Color(239, 68, 68),
            badge1X + badge1W, badge1Y, new Color(220, 38, 38)
        );
        g2.setPaint(b1Grad);
        g2.fillRoundRect(badge1X, badge1Y, badge1W, badge1H, 19, 19);
        g2.setColor(new Color(255, 215, 0));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(badge1X, badge1Y, badge1W, badge1H, 19, 19);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(fontName, Font.BOLD, 17));
        g2.drawString("🔥 २०२६-२०२७ रेडी", badge1X + 16, badge1Y + 25);

        // Floating Badge 2 (Bottom-Right of Phone): "⚡ जलद आणि सुरक्षित"
        int badge2W = 180;
        int badge2H = 38;
        int badge2X = x + w - 160;
        int badge2Y = y + h - 70;
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRoundRect(badge2X + 4, badge2Y + 4, badge2W, badge2H, 19, 19);

        GradientPaint b2Grad = new GradientPaint(
            badge2X, badge2Y, new Color(16, 185, 129),
            badge2X + badge2W, badge2Y, new Color(5, 150, 105)
        );
        g2.setPaint(b2Grad);
        g2.fillRoundRect(badge2X, badge2Y, badge2W, badge2H, 19, 19);
        g2.setColor(new Color(255, 255, 255));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(badge2X, badge2Y, badge2W, badge2H, 19, 19);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(fontName, Font.BOLD, 17));
        g2.drawString("⚡ १००% मोफत ॲप", badge2X + 18, badge2Y + 25);
    }

    // ==========================================================
    // HELPER: SCANNER CORNERS
    // ==========================================================
    private static void drawScannerCorners(Graphics2D g2, int x, int y, int w, int h, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int len = 24;

        // Top-left
        g2.drawLine(x, y + len, x, y);
        g2.drawLine(x, y, x + len, y);

        // Top-right
        g2.drawLine(x + w - len, y, x + w, y);
        g2.drawLine(x + w, y, x + w, y + len);

        // Bottom-left
        g2.drawLine(x, y + h - len, x, y + h);
        g2.drawLine(x, y + h, x + len, y + h);

        // Bottom-right
        g2.drawLine(x + w - len, y + h, x + w, y + h);
        g2.drawLine(x + w, y + h - len, x + w, y + h);
    }

    // ==========================================================
    // HELPER: MANDALA MOTIF
    // ==========================================================
    private static void drawMandalaMotif(Graphics2D g2, int cx, int cy, int radius, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g2.drawOval(cx - (radius * 3 / 4), cy - (radius * 3 / 4), radius * 3 / 2, radius * 3 / 2);
        g2.drawOval(cx - (radius / 2), cy - (radius / 2), radius, radius);

        // Petal rings
        int petals = 16;
        for (int i = 0; i < petals; i++) {
            double angle = Math.toRadians(i * (360.0 / petals));
            int px = cx + (int) ((radius * 0.75) * Math.cos(angle));
            int py = cy + (int) ((radius * 0.75) * Math.sin(angle));
            g2.drawOval(px - 14, py - 14, 28, 28);
        }
    }

    // ==========================================================
    // HELPER: 4-POINT SHINING STAR
    // ==========================================================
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

        // Glow center dot
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 2, cy - 2, 4, 4);
    }

    // ==========================================================
    // HELPER: FESTIVE BORDERS & CORNERS
    // ==========================================================
    private static void drawFestiveBorders(Graphics2D g2, int width, int height) {
        // Outer Gold Line
        g2.setColor(new Color(255, 215, 0, 110));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(20, 20, width - 40, height - 40, 32, 32);

        // Inner Delicate Accent Line
        g2.setColor(new Color(255, 215, 0, 50));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(28, 28, width - 56, height - 56, 24, 24);

        // 4 Corner Festive Ornaments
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
