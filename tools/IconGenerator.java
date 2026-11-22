import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class IconGenerator {

    public static void main(String[] args) {
        try {
            System.out.println("Starting Play Store Icon 512x512 Generation...");

            // Check available fonts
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
            System.out.println("Selected Font for Devanagari: " + devanagariFont);

            int size = 512;
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();

            // Set maximum rendering hints
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            // 1. Full Canvas Background: Deep Royal Navy Blue to Midnight Indigo Radial Gradient
            Point2D center = new Point2D.Float(256f, 220f);
            float radius = 360f;
            float[] dist = {0.0f, 0.45f, 0.75f, 1.0f};
            Color[] colors = {
                new Color(0x18, 0x3E, 0x88), // Luminous Royal Blue Center
                new Color(0x10, 0x2A, 0x62), // Classic Kalnirnay Navy Blue
                new Color(0x0A, 0x1B, 0x42), // Deep Midnight Blue
                new Color(0x05, 0x0E, 0x24)  // Outer Edge
            };
            RadialGradientPaint bgPaint = new RadialGradientPaint(center, radius, dist, colors);
            g2.setPaint(bgPaint);
            g2.fillRect(0, 0, size, size);

            // 2. Subtle Auspicious Radiance Rays in Background
            int bgRayCount = 48;
            for (int i = 0; i < bgRayCount; i++) {
                double angle = i * (Math.PI * 2.0 / bgRayCount);
                Path2D.Float ray = new Path2D.Float();
                float rInner = 80f;
                float rOuter = 340f;
                double halfA = Math.PI / (bgRayCount * 2.0);

                ray.moveTo((float)(center.getX() + rInner * Math.cos(angle - halfA)), (float)(center.getY() + rInner * Math.sin(angle - halfA)));
                ray.lineTo((float)(center.getX() + rOuter * Math.cos(angle - halfA * 0.3)), (float)(center.getY() + rOuter * Math.sin(angle - halfA * 0.3)));
                ray.lineTo((float)(center.getX() + rOuter * Math.cos(angle + halfA * 0.3)), (float)(center.getY() + rOuter * Math.sin(angle + halfA * 0.3)));
                ray.lineTo((float)(center.getX() + rInner * Math.cos(angle + halfA)), (float)(center.getY() + rInner * Math.sin(angle + halfA)));
                ray.closePath();

                if (i % 2 == 0) {
                    g2.setColor(new Color(255, 215, 0, 14));
                } else {
                    g2.setColor(new Color(255, 193, 7, 7));
                }
                g2.fill(ray);
            }

            // 3. Subtle Inner Frame with Inset (Safe Zone guide & luxury border)
            float inset = 24f;
            RoundRectangle2D.Float frame = new RoundRectangle2D.Float(inset, inset, size - 2 * inset, size - 2 * inset, 44f, 44f);
            g2.setColor(new Color(255, 215, 0, 40));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(frame);

            // Corner ornamental accents
            float[][] corners = {
                {inset + 14f, inset + 14f},
                {size - inset - 14f, inset + 14f},
                {inset + 14f, size - inset - 14f},
                {size - inset - 14f, size - inset - 14f}
            };
            for (float[] c : corners) {
                g2.setColor(new Color(255, 215, 0, 80));
                g2.fill(new Ellipse2D.Float(c[0] - 3f, c[1] - 3f, 6f, 6f));
                g2.setColor(new Color(255, 215, 0, 40));
                g2.draw(new Ellipse2D.Float(c[0] - 7f, c[1] - 7f, 14f, 14f));
            }

            // 4. Grand Auspicious Sun Rays (16 Primary + 16 Secondary Rays)
            float sunX = 256f;
            float sunY = 195f;

            // Outer Soft Gold Halo
            RadialGradientPaint haloPaint = new RadialGradientPaint(
                new Point2D.Float(sunX, sunY),
                180f,
                new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(255, 215, 0, 90), new Color(255, 180, 0, 30), new Color(255, 180, 0, 0)}
            );
            g2.setPaint(haloPaint);
            g2.fill(new Ellipse2D.Float(sunX - 180f, sunY - 180f, 360f, 360f));

            // Primary 16 Golden Rays
            int numRays = 16;
            for (int i = 0; i < numRays; i++) {
                double angle = i * (Math.PI * 2.0 / numRays) - (Math.PI / 2.0);
                boolean isMajor = (i % 2 == 0);
                float rOuter = isMajor ? 162f : 144f;
                float rInner = 104f;
                float baseWidth = isMajor ? 10f : 8f;
                double baseAngle = Math.atan2(baseWidth, rInner);

                Path2D.Float ray = new Path2D.Float();
                ray.moveTo((float)(sunX + rOuter * Math.cos(angle)), (float)(sunY + rOuter * Math.sin(angle)));
                ray.lineTo((float)(sunX + rInner * Math.cos(angle - baseAngle)), (float)(sunY + rInner * Math.sin(angle - baseAngle)));
                ray.lineTo((float)(sunX + rInner * Math.cos(angle + baseAngle)), (float)(sunY + rInner * Math.sin(angle + baseAngle)));
                ray.closePath();

                GradientPaint rayGrad = new GradientPaint(
                    (float)(sunX + rInner * Math.cos(angle)), (float)(sunY + rInner * Math.sin(angle)),
                    new Color(0xFF, 0xEA, 0x60),
                    (float)(sunX + rOuter * Math.cos(angle)), (float)(sunY + rOuter * Math.sin(angle)),
                    isMajor ? new Color(0xF5, 0x9E, 0x0B) : new Color(0xD9, 0x77, 0x06)
                );
                g2.setPaint(rayGrad);
                g2.fill(ray);

                // Golden highlight stroke
                g2.setColor(new Color(255, 255, 220, 180));
                g2.setStroke(new BasicStroke(0.8f));
                g2.draw(ray);
            }

            // 5. Outer Ornate Golden Mandala Ring
            float ringR = 106f;
            GradientPaint ringGrad = new GradientPaint(
                sunX - ringR, sunY - ringR, new Color(0xFF, 0xFA, 0x8A),
                sunX + ringR, sunY + ringR, new Color(0xD9, 0x77, 0x06)
            );
            g2.setPaint(ringGrad);
            g2.setStroke(new BasicStroke(6f));
            g2.draw(new Ellipse2D.Float(sunX - ringR, sunY - ringR, ringR * 2, ringR * 2));

            // Auspicious Pearl/Bead Ring
            int beadCount = 36;
            float beadR = 98f;
            for (int i = 0; i < beadCount; i++) {
                double angle = i * (Math.PI * 2.0 / beadCount);
                float bx = (float)(sunX + beadR * Math.cos(angle));
                float by = (float)(sunY + beadR * Math.sin(angle));
                g2.setColor(new Color(0xFF, 0xF9, 0xD2));
                g2.fill(new Ellipse2D.Float(bx - 2.5f, by - 2.5f, 5f, 5f));
            }

            // Inner Accent Ring
            float innerRingR = 91f;
            g2.setColor(new Color(0xB4, 0x53, 0x09));
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new Ellipse2D.Float(sunX - innerRingR, sunY - innerRingR, innerRingR * 2, innerRingR * 2));

            // 6. Central Sun Disc (Luminous Ivory with Golden Glow)
            float discR = 88f;
            RadialGradientPaint discGrad = new RadialGradientPaint(
                new Point2D.Float(sunX - 18f, sunY - 18f),
                discR * 1.25f,
                new float[]{0.0f, 0.6f, 0.9f, 1.0f},
                new Color[]{
                    new Color(0xFF, 0xFF, 0xFA), // Glowing highlight
                    new Color(0xFF, 0xF8, 0xE6), // Warm sacred cream
                    new Color(0xFF, 0xE4, 0x94), // Gold rim transition
                    new Color(0xEA, 0xAC, 0x1B)  // Golden amber rim
                }
            );
            g2.setPaint(discGrad);
            g2.fill(new Ellipse2D.Float(sunX - discR, sunY - discR, discR * 2, discR * 2));

            g2.setColor(new Color(0xB4, 0x53, 0x09, 180));
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new Ellipse2D.Float(sunX - discR, sunY - discR, discR * 2, discR * 2));

            // 7. Divine Sacred 'ॐ' Motif (Rendered in majestic Royal Navy & Saffron)
            float omScale = 2.55f;
            float omX = sunX - 54f * omScale;
            float omY = sunY - 54f * omScale;

            Path2D.Float omBody = new Path2D.Float();
            omBody.moveTo(omX + 46.5f * omScale, omY + 47.5f * omScale);
            omBody.curveTo(omX + 46.5f * omScale, omY + 43.0f * omScale, omX + 50.0f * omScale, omY + 40.5f * omScale, omX + 54.0f * omScale, omY + 40.5f * omScale);
            omBody.curveTo(omX + 57.5f * omScale, omY + 40.5f * omScale, omX + 60.5f * omScale, omY + 42.5f * omScale, omX + 60.5f * omScale, omY + 46.0f * omScale);
            omBody.curveTo(omX + 60.5f * omScale, omY + 49.0f * omScale, omX + 57.5f * omScale, omY + 51.5f * omScale, omX + 54.5f * omScale, omY + 52.0f * omScale);
            omBody.curveTo(omX + 53.5f * omScale, omY + 52.2f * omScale, omX + 52.5f * omScale, omY + 52.0f * omScale, omX + 52.5f * omScale, omY + 53.0f * omScale);
            omBody.curveTo(omX + 52.5f * omScale, omY + 54.0f * omScale, omX + 53.5f * omScale, omY + 54.0f * omScale, omX + 54.5f * omScale, omY + 54.2f * omScale);
            omBody.curveTo(omX + 58.5f * omScale, omY + 54.8f * omScale, omX + 62.0f * omScale, omY + 57.5f * omScale, omX + 62.0f * omScale, omY + 62.0f * omScale);
            omBody.curveTo(omX + 62.0f * omScale, omY + 67.0f * omScale, omX + 57.5f * omScale, omY + 70.5f * omScale, omX + 52.0f * omScale, omY + 70.5f * omScale);
            omBody.curveTo(omX + 46.5f * omScale, omY + 70.5f * omScale, omX + 44.0f * omScale, omY + 67.0f * omScale, omX + 44.0f * omScale, omY + 63.5f * omScale);
            omBody.curveTo(omX + 44.0f * omScale, omY + 62.0f * omScale, omX + 45.0f * omScale, omY + 61.2f * omScale, omX + 46.2f * omScale, omY + 61.2f * omScale);
            omBody.curveTo(omX + 47.5f * omScale, omY + 61.2f * omScale, omX + 48.2f * omScale, omY + 62.2f * omScale, omX + 48.2f * omScale, omY + 63.5f * omScale);
            omBody.curveTo(omX + 48.2f * omScale, omY + 65.5f * omScale, omX + 50.0f * omScale, omY + 67.0f * omScale, omX + 52.5f * omScale, omY + 67.0f * omScale);
            omBody.curveTo(omX + 55.5f * omScale, omY + 67.0f * omScale, omX + 57.5f * omScale, omY + 64.8f * omScale, omX + 57.5f * omScale, omY + 61.8f * omScale);
            omBody.curveTo(omX + 57.5f * omScale, omY + 58.2f * omScale, omX + 54.5f * omScale, omY + 56.5f * omScale, omX + 51.0f * omScale, omY + 56.5f * omScale);
            omBody.lineTo(omX + 49.5f * omScale, omY + 56.5f * omScale);
            omBody.curveTo(omX + 48.5f * omScale, omY + 56.5f * omScale, omX + 48.0f * omScale, omY + 55.8f * omScale, omX + 48.0f * omScale, omY + 55.0f * omScale);
            omBody.curveTo(omX + 48.0f * omScale, omY + 54.2f * omScale, omX + 48.5f * omScale, omY + 53.5f * omScale, omX + 49.5f * omScale, omY + 53.5f * omScale);
            omBody.lineTo(omX + 51.0f * omScale, omY + 53.5f * omScale);
            omBody.curveTo(omX + 54.5f * omScale, omY + 53.5f * omScale, omX + 56.5f * omScale, omY + 51.2f * omScale, omX + 56.5f * omScale, omY + 47.0f * omScale);
            omBody.curveTo(omX + 56.5f * omScale, omY + 44.2f * omScale, omX + 54.8f * omScale, omY + 43.0f * omScale, omX + 53.2f * omScale, omY + 43.0f * omScale);
            omBody.curveTo(omX + 51.0f * omScale, omY + 43.0f * omScale, omX + 49.5f * omScale, omY + 44.5f * omScale, omX + 49.5f * omScale, omY + 46.8f * omScale);
            omBody.curveTo(omX + 49.5f * omScale, omY + 47.8f * omScale, omX + 48.8f * omScale, omY + 48.5f * omScale, omX + 47.8f * omScale, omY + 48.5f * omScale);
            omBody.closePath();

            Path2D.Float omTail = new Path2D.Float();
            omTail.moveTo(omX + 55.0f * omScale, omY + 54.0f * omScale);
            omTail.curveTo(omX + 58.5f * omScale, omY + 54.0f * omScale, omX + 63.5f * omScale, omY + 51.0f * omScale, omX + 64.5f * omScale, omY + 44.0f * omScale);
            omTail.curveTo(omX + 64.8f * omScale, omY + 42.0f * omScale, omX + 66.0f * omScale, omY + 41.5f * omScale, omX + 67.0f * omScale, omY + 42.0f * omScale);
            omTail.curveTo(omX + 68.0f * omScale, omY + 42.8f * omScale, omX + 67.8f * omScale, omY + 44.5f * omScale, omX + 66.8f * omScale, omY + 47.0f * omScale);
            omTail.curveTo(omX + 65.0f * omScale, omY + 51.5f * omScale, omX + 60.5f * omScale, omY + 56.0f * omScale, omX + 55.5f * omScale, omY + 56.5f * omScale);
            omTail.curveTo(omX + 54.5f * omScale, omY + 56.6f * omScale, omX + 54.2f * omScale, omY + 55.5f * omScale, omX + 54.5f * omScale, omY + 54.8f * omScale);
            omTail.closePath();

            Path2D.Float omMoon = new Path2D.Float();
            omMoon.moveTo(omX + 60.0f * omScale, omY + 38.0f * omScale);
            omMoon.curveTo(omX + 62.5f * omScale, omY + 38.0f * omScale, omX + 65.0f * omScale, omY + 39.5f * omScale, omX + 66.0f * omScale, omY + 41.5f * omScale);
            omMoon.curveTo(omX + 64.5f * omScale, omY + 40.8f * omScale, omX + 62.5f * omScale, omY + 40.5f * omScale, omX + 60.5f * omScale, omY + 41.0f * omScale);
            omMoon.curveTo(omX + 59.8f * omScale, omY + 41.2f * omScale, omX + 59.2f * omScale, omY + 40.5f * omScale, omX + 59.5f * omScale, omY + 39.8f * omScale);
            omMoon.closePath();

            Ellipse2D.Float omBindu = new Ellipse2D.Float(
                omX + (63.5f - 1.8f) * omScale,
                omY + 35.5f * omScale,
                3.6f * omScale,
                3.6f * omScale
            );

            // Om Fill: Royal Navy Gradient
            LinearGradientPaint omPaint = new LinearGradientPaint(
                new Point2D.Float(sunX, sunY - 45f),
                new Point2D.Float(sunX, sunY + 45f),
                new float[]{0f, 1f},
                new Color[]{new Color(0x0C, 0x22, 0x56), new Color(0x1A, 0x3E, 0x82)}
            );
            g2.setPaint(omPaint);
            g2.fill(omBody);
            g2.fill(omTail);
            g2.fill(omMoon);
            g2.fill(omBindu);

            // Subtle Om Gold Shimmer Stroke
            g2.setColor(new Color(212, 175, 55, 120));
            g2.setStroke(new BasicStroke(0.8f));
            g2.draw(omBody);
            g2.draw(omTail);

            // 8. Bottom Authentic Brand Plaque ("वेद दिनदर्शिका २०२७")
            float plaqueW = 410f;
            float plaqueH = 115f;
            float plaqueX = (size - plaqueW) / 2f;
            float plaqueY = 360f;

            // Soft Drop Shadow behind Plaque
            g2.setColor(new Color(0, 0, 0, 95));
            g2.fill(new RoundRectangle2D.Float(plaqueX, plaqueY + 5, plaqueW, plaqueH, 38f, 38f));

            // Plaque Body: Deep Auspicious Maroon / Saffron Base
            LinearGradientPaint plaqueGrad = new LinearGradientPaint(
                new Point2D.Float(plaqueX, plaqueY),
                new Point2D.Float(plaqueX, plaqueY + plaqueH),
                new float[]{0f, 0.5f, 1f},
                new Color[]{
                    new Color(0xA3, 0x1D, 0x1D), // Vibrant Maroon Top
                    new Color(0x88, 0x13, 0x13), // Rich Crimson
                    new Color(0x5E, 0x0C, 0x0C)  // Deep Velvet Maroon Base
                }
            );
            g2.setPaint(plaqueGrad);
            g2.fill(new RoundRectangle2D.Float(plaqueX, plaqueY, plaqueW, plaqueH, 38f, 38f));

            // Plaque Outer Golden Border
            GradientPaint goldBorder = new GradientPaint(
                plaqueX, plaqueY, new Color(0xFF, 0xEB, 0x85),
                plaqueX + plaqueW, plaqueY + plaqueH, new Color(0xC7, 0x80, 0x06)
            );
            g2.setPaint(goldBorder);
            g2.setStroke(new BasicStroke(3.8f));
            g2.draw(new RoundRectangle2D.Float(plaqueX, plaqueY, plaqueW, plaqueH, 38f, 38f));

            // Plaque Inner Filigree Border
            g2.setColor(new Color(255, 235, 150, 100));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(plaqueX + 6, plaqueY + 6, plaqueW - 12, plaqueH - 12, 28f, 28f));

            // Decorative Corner Dots on Plaque
            g2.setColor(new Color(0xFF, 0xD7, 0x00));
            g2.fill(new Ellipse2D.Float(plaqueX + 22, plaqueY + plaqueH / 2 - 4, 8f, 8f));
            g2.fill(new Ellipse2D.Float(plaqueX + plaqueW - 30, plaqueY + plaqueH / 2 - 4, 8f, 8f));

            // 9. Devanagari Typography: "वेद" and "दिनदर्शिका २०२७"
            Font fontTitle = new Font(devanagariFont, Font.BOLD, 46);
            g2.setFont(fontTitle);
            FontMetrics fmTitle = g2.getFontMetrics();
            String titleText = "वेद";
            int titleW = fmTitle.stringWidth(titleText);
            float titleX = plaqueX + (plaqueW - titleW) / 2f;
            float titleY = plaqueY + 50f;

            // Title Drop Shadow
            g2.setColor(new Color(0, 0, 0, 180));
            g2.drawString(titleText, titleX + 2f, titleY + 2f);

            // Title Golden Gradient Fill
            LinearGradientPaint titleGrad = new LinearGradientPaint(
                new Point2D.Float(titleX, titleY - 40f),
                new Point2D.Float(titleX, titleY),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0xFF, 0xFF, 0xF0), new Color(0xFF, 0xE2, 0x82), new Color(0xFF, 0xC1, 0x07)}
            );
            g2.setPaint(titleGrad);
            g2.drawString(titleText, titleX, titleY);

            // Subtitle: "दिनदर्शिका २०२७"
            Font fontSub = new Font(devanagariFont, Font.BOLD, 26);
            g2.setFont(fontSub);
            FontMetrics fmSub = g2.getFontMetrics();
            String subText = "दिनदर्शिका २०२७";
            int subW = fmSub.stringWidth(subText);
            float subX = plaqueX + (plaqueW - subW) / 2f;
            float subY = plaqueY + 92f;

            // Subtitle Drop Shadow
            g2.setColor(new Color(0, 0, 0, 160));
            g2.drawString(subText, subX + 1.5f, subY + 1.5f);

            // Subtitle Warm Ivory Fill
            g2.setColor(new Color(0xFF, 0xFA, 0xDC));
            g2.drawString(subText, subX, subY);

            g2.dispose();

            // Save output files
            File rootOut = new File("play_store_icon_512.png");
            ImageIO.write(image, "PNG", rootOut);
            System.out.println("SUCCESS: Generated " + rootOut.getAbsolutePath() + " (" + rootOut.length() + " bytes)");

            File appOut = new File("app/src/main/play_store_icon_512.png");
            ImageIO.write(image, "PNG", appOut);
            System.out.println("SUCCESS: Generated " + appOut.getAbsolutePath() + " (" + appOut.length() + " bytes)");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
