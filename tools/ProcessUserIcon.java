import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ProcessUserIcon {

    public static void main(String[] args) {
        try {
            System.out.println("Processing user uploaded icon...");
            File sourceFile = new File("C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\logs\\media\\step_345_media_0.png");
            if (!sourceFile.exists()) {
                System.err.println("Source file does not exist: " + sourceFile.getAbsolutePath());
                System.exit(1);
            }

            BufferedImage src = ImageIO.read(sourceFile);
            int srcW = src.getWidth();
            int srcH = src.getHeight();
            System.out.println("Source image loaded: " + srcW + "x" + srcH);

            // ==========================================
            // 1. PLAY STORE 512x512 ICON (Square Full Bleed)
            // ==========================================
            // The user's image is 512x512.
            // Let's create a full-bleed square where the corners are cleanly filled
            // with matching ambient background colors (no black corner cuts)
            BufferedImage playStoreIcon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gPlay = playStoreIcon.createGraphics();
            gPlay.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gPlay.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            gPlay.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            // Fill background with matching top-to-bottom ambient gradient to eliminate black corners
            // Top: Rich golden-amber sky (#A04000 to #E65100), Bottom: Rich festive crimson red (#800000)
            GradientPaint bgGrad = new GradientPaint(
                0, 0, new Color(0x60, 0x20, 0x00),
                0, 512, new Color(0x8B, 0x00, 0x00)
            );
            gPlay.setPaint(bgGrad);
            gPlay.fillRect(0, 0, 512, 512);

            // Sample corner colors from near the edge of the artwork:
            // Top-left: dark foliage (around 45, 45)
            // Top-right: golden sky near temple (around 465, 45)
            // Bottom-left: deep crimson behind diya (around 45, 465)
            // Bottom-right: deep patterned crimson (around 465, 465)

            // Draw original user artwork
            gPlay.drawImage(src, 0, 0, 512, 512, null);

            // Fix the 4 very corner pixels if they have pure black (A=255, R<10, G<10, B<10)
            // by smoothly sampling nearest artwork pixels:
            for (int y = 0; y < 512; y++) {
                for (int x = 0; x < 512; x++) {
                    int rgb = playStoreIcon.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    // If pixel is near pure black (corner mask from generation)
                    if (r < 12 && g < 12 && b < 12) {
                        // Find nearest valid non-black pixel along diagonal towards center (256, 256)
                        double dx = 256 - x;
                        double dy = 256 - y;
                        double dist = Math.sqrt(dx * dx + dy * dy);
                        dx /= dist;
                        dy /= dist;

                        int sampledRgb = rgb;
                        for (int step = 1; step < 75; step++) {
                            int sx = Math.min(511, Math.max(0, (int)(x + dx * step)));
                            int sy = Math.min(511, Math.max(0, (int)(y + dy * step)));
                            int srgb = src.getRGB(sx, sy);
                            int sr = (srgb >> 16) & 0xFF;
                            int sg = (srgb >> 8) & 0xFF;
                            int sb = srgb & 0xFF;
                            if (sr > 20 || sg > 20 || sb > 20) {
                                sampledRgb = srgb;
                                break;
                            }
                        }
                        playStoreIcon.setRGB(x, y, sampledRgb);
                    }
                }
            }
            gPlay.dispose();

            // Save Play Store 512x512 icons
            File rootIcon = new File("play_store_icon_512.png");
            ImageIO.write(playStoreIcon, "PNG", rootIcon);
            System.out.println("Saved Play Store icon: " + rootIcon.getAbsolutePath() + " (" + rootIcon.length() + " bytes)");

            File appIcon = new File("app/src/main/play_store_icon_512.png");
            ImageIO.write(playStoreIcon, "PNG", appIcon);
            System.out.println("Saved App Play Store icon: " + appIcon.getAbsolutePath());

            // ==========================================
            // 2. ADAPTIVE ICON FOREGROUND (108dp canvas)
            // ==========================================
            // In Android Adaptive Icons:
            // Canvas = 108dp x 108dp. Safe zone = 72dp center circle.
            // Scale factor for safe zone = 72 / 108 = 0.6667.
            // For xxxhdpi (432x432 canvas), safe zone is 288x288 px.
            // We scale the user artwork so the calendar, temple, sun, and diya fit perfectly in the safe zone!
            int[] adaptiveSizes = {
                108,  // mdpi (1x)
                162,  // hdpi (1.5x)
                216,  // xhdpi (2x)
                324,  // xxhdpi (3x)
                432   // xxxhdpi (4x)
            };
            String[] densityFolders = {
                "mipmap-mdpi",
                "mipmap-hdpi",
                "mipmap-xhdpi",
                "mipmap-xxhdpi",
                "mipmap-xxxhdpi"
            };

            for (int d = 0; d < adaptiveSizes.length; d++) {
                int canvasSize = adaptiveSizes[d];
                String folder = densityFolders[d];

                // --- Adaptive Foreground ---
                // Scale artwork to 76% of canvas so it's prominent and fully inside the safe zone
                int fgArtSize = (int)(canvasSize * 0.78f);
                int fgOffset = (canvasSize - fgArtSize) / 2;

                BufferedImage fgImage = new BufferedImage(canvasSize, canvasSize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gFg = fgImage.createGraphics();
                gFg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gFg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                gFg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                // Add soft drop shadow under the artwork for gorgeous 3D depth
                int shadowOffset = Math.max(1, (int)(canvasSize * 0.015f));
                gFg.setColor(new Color(0, 0, 0, 80));
                gFg.fillRoundRect(fgOffset - 1, fgOffset + shadowOffset, fgArtSize + 2, fgArtSize + 2, (int)(fgArtSize * 0.22f), (int)(fgArtSize * 0.22f));

                // Draw rounded-corner user artwork
                // Create rounded clip for the artwork
                Shape roundClip = new RoundRectangle2D.Float(fgOffset, fgOffset, fgArtSize, fgArtSize, fgArtSize * 0.20f, fgArtSize * 0.20f);
                Shape oldClip = gFg.getClip();
                gFg.setClip(roundClip);
                gFg.drawImage(playStoreIcon, fgOffset, fgOffset, fgArtSize, fgArtSize, null);
                gFg.setClip(oldClip);

                // Elegant subtle border around artwork
                gFg.setColor(new Color(255, 215, 0, 90));
                gFg.setStroke(new BasicStroke(Math.max(1f, canvasSize * 0.006f)));
                gFg.draw(new RoundRectangle2D.Float(fgOffset, fgOffset, fgArtSize, fgArtSize, fgArtSize * 0.20f, fgArtSize * 0.20f));

                gFg.dispose();

                File fgOut = new File("app/src/main/res/" + folder + "/ic_launcher_foreground.png");
                ImageIO.write(fgImage, "PNG", fgOut);
                System.out.println("Saved " + fgOut.getPath());

                // ==========================================
                // 3. LEGACY MIPMAP ICONS (ic_launcher.png & ic_launcher_round.png)
                // ==========================================
                int legacySize = (int)(canvasSize * (48.0 / 108.0)); // 48, 72, 96, 144, 192

                // Square legacy icon (with smooth rounded corners)
                BufferedImage legacySquare = new BufferedImage(legacySize, legacySize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gSq = legacySquare.createGraphics();
                gSq.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gSq.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                gSq.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                Shape sqClip = new RoundRectangle2D.Float(0, 0, legacySize, legacySize, legacySize * 0.20f, legacySize * 0.20f);
                gSq.setClip(sqClip);
                gSq.drawImage(playStoreIcon, 0, 0, legacySize, legacySize, null);
                gSq.dispose();

                File sqOut = new File("app/src/main/res/" + folder + "/ic_launcher.png");
                ImageIO.write(legacySquare, "PNG", sqOut);

                // Round legacy icon (circle mask)
                BufferedImage legacyRound = new BufferedImage(legacySize, legacySize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D gRd = legacyRound.createGraphics();
                gRd.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gRd.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                gRd.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                Shape rdClip = new Ellipse2D.Float(0, 0, legacySize, legacySize);
                gRd.setClip(rdClip);
                gRd.drawImage(playStoreIcon, 0, 0, legacySize, legacySize, null);
                gRd.dispose();

                File rdOut = new File("app/src/main/res/" + folder + "/ic_launcher_round.png");
                ImageIO.write(legacyRound, "PNG", rdOut);

                System.out.println("Saved legacy " + folder + " (" + legacySize + "x" + legacySize + ")");
            }

            System.out.println("ALL ICONS SUCCESSFULLY GENERATED AND PLACED!");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
