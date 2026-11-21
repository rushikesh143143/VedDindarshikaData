import math
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

# 1. Canvas Dimensions
WIDTH = 512
HEIGHT = 512

img = Image.new('RGBA', (WIDTH, HEIGHT), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

# 2. Fonts
FONT_PATH = r'C:\Windows\Fonts\Nirmala.ttc'
font_title = ImageFont.truetype(FONT_PATH, 32, index=1)      # Bold
font_year_large = ImageFont.truetype(FONT_PATH, 108, index=1) # Big 2027
font_year_marathi = ImageFont.truetype(FONT_PATH, 42, index=1)
font_marathi = ImageFont.truetype(FONT_PATH, 36, index=1)
font_banner = ImageFont.truetype(FONT_PATH, 28, index=1)
font_small = ImageFont.truetype(FONT_PATH, 22, index=1)

# 3. Background: Deep Royal Maroon / Crimson Radial Gradient
cx, cy = WIDTH // 2, HEIGHT // 2
bg_img = Image.new('RGBA', (WIDTH, HEIGHT))
bg_pixels = bg_img.load()

for y in range(HEIGHT):
    for x in range(WIDTH):
        dx = x - cx
        dy = y - cy
        dist = math.sqrt(dx * dx + dy * dy)
        t = min(dist / 340.0, 1.0)
        # Deep Maroon center (140, 12, 30) -> Darker Maroon/Burgundy edges (70, 4, 12)
        r = int(145 * (1.0 - t * 0.55))
        g = int(14 * (1.0 - t * 0.7))
        b = int(32 * (1.0 - t * 0.7))
        bg_pixels[x, y] = (r, g, b, 255)

img.paste(bg_img, (0, 0))
draw = ImageDraw.Draw(img)

# 4. Outer Ornate Golden Filigree Frame
draw.rounded_rectangle([14, 14, WIDTH - 14, HEIGHT - 14], radius=44, outline=(255, 215, 0, 220), width=4)
draw.rounded_rectangle([22, 22, WIDTH - 22, HEIGHT - 22], radius=38, outline=(255, 240, 160, 110), width=2)

# Corner Sacred Dots
for dot_x in [34, WIDTH - 34]:
    for dot_y in [34, HEIGHT - 34]:
        draw.ellipse([dot_x - 6, dot_y - 6, dot_x + 6, dot_y + 6], fill=(255, 215, 0, 240))
        draw.ellipse([dot_x - 3, dot_y - 3, dot_x + 3, dot_y + 3], fill=(255, 255, 255, 255))

# 5. Traditional Calendar Page Card (Floating in center)
# Card bounds: [54, 70, 458, 442]
card_left, card_top, card_right, card_bottom = 58, 68, 454, 436

# Drop shadow for card
shadow = Image.new('RGBA', (WIDTH, HEIGHT), (0, 0, 0, 0))
sdraw = ImageDraw.Draw(shadow)
sdraw.rounded_rectangle([card_left + 4, card_top + 10, card_right + 4, card_bottom + 12], radius=28, fill=(15, 2, 4, 170))
shadow = shadow.filter(ImageFilter.GaussianBlur(10))
img = Image.alpha_composite(img, shadow)
draw = ImageDraw.Draw(img)

# Card Background: Rich Ivory / Cream with warm gradient
card_img = Image.new('RGBA', (WIDTH, HEIGHT), (0, 0, 0, 0))
cdraw = ImageDraw.Draw(card_img)
cdraw.rounded_rectangle([card_left, card_top, card_right, card_bottom], radius=26, fill=(255, 254, 248, 255), outline=(218, 165, 32, 230), width=3)
img = Image.alpha_composite(img, card_img)
draw = ImageDraw.Draw(img)

# 6. Top Calendar Binder Ribbon (Deep Crimson Header)
header_h = 96
draw.rounded_rectangle([card_left, card_top, card_right, card_top + header_h], radius=26, fill=(185, 18, 38, 255))
# Flat bottom for the header so it joins cleanly with the card body
draw.rectangle([card_left, card_top + header_h - 26, card_right, card_top + header_h], fill=(185, 18, 38, 255))
# Gold separation bar
draw.line([card_left, card_top + header_h, card_right, card_top + header_h], fill=(255, 215, 0, 255), width=3)

# Golden Metallic Spiral Hanging Rings (Top loops)
ring_y = card_top + 4
for ring_x in [130, 200, 312, 382]:
    # Ring slot hole
    draw.rounded_rectangle([ring_x - 10, ring_y - 12, ring_x + 10, ring_y + 16], radius=8, fill=(40, 4, 8, 255))
    # Metallic gold ring
    draw.rounded_rectangle([ring_x - 7, ring_y - 18, ring_x + 7, ring_y + 12], radius=7, outline=(255, 220, 100, 255), width=4)
    draw.ellipse([ring_x - 3, ring_y - 14, ring_x + 3, ring_y - 8], fill=(255, 255, 255, 230))

# Header Text: "मराठी दिनदर्शिका"
title_text = "मराठी दिनदर्शिका"
t_bbox = draw.textbbox((0, 0), title_text, font=font_title)
t_w = t_bbox[2] - t_bbox[0]
draw.text(((WIDTH - t_w) // 2 + 1, card_top + 39), title_text, font=font_title, fill=(50, 2, 6, 180)) # subtle shadow
draw.text(((WIDTH - t_w) // 2, card_top + 38), title_text, font=font_title, fill=(255, 238, 140, 255))

# 7. Calendar Card Body (White section)

# A. Centerpiece: Big Bold "2027" and "२०२७"
year_text = "2027"
y_bbox = draw.textbbox((0, 0), year_text, font=font_year_large)
y_w = y_bbox[2] - y_bbox[0]
year_y = card_top + header_h + 16

# Draw 3D Golden Gradient effect for "2027"
# Deep gold shadow
draw.text(((WIDTH - y_w) // 2 + 2, year_y + 3), year_text, font=font_year_large, fill=(160, 80, 0, 160))
# Vibrant Crimson-Red/Gold core
draw.text(((WIDTH - y_w) // 2, year_y), year_text, font=font_year_large, fill=(185, 20, 30, 255))

# B. Marathi Digits & Brand Ribbon: "वेद पंचांग • २०२७"
sub_text = "वेद पंचांग • २०२७"
s_bbox = draw.textbbox((0, 0), sub_text, font=font_marathi)
s_w = s_bbox[2] - s_bbox[0]
sub_y = year_y + 104
draw.text(((WIDTH - s_w) // 2 + 1, sub_y + 1), sub_text, font=font_marathi, fill=(180, 140, 20, 200))
draw.text(((WIDTH - s_w) // 2, sub_y), sub_text, font=font_marathi, fill=(180, 83, 9, 255))

# C. Traditional Sacred Decorative Symbols (Sun / Moon / Tilak)
# Left: Radiant Golden Sun
sun_cx, sun_cy = card_left + 48, year_y + 54
draw.ellipse([sun_cx - 16, sun_cy - 16, sun_cx + 16, sun_cy + 16], fill=(245, 158, 11, 255), outline=(217, 119, 6, 255), width=2)
for i in range(12):
    angle = i * (2 * math.pi / 12)
    sx1 = sun_cx + math.cos(angle) * 19
    sy1 = sun_cy + math.sin(angle) * 19
    sx2 = sun_cx + math.cos(angle) * 26
    sy2 = sun_cy + math.sin(angle) * 26
    draw.line([sx1, sy1, sx2, sy2], fill=(245, 158, 11, 255), width=3)

# Right: Sacred Crescent Moon with Star / Bindi
moon_cx, moon_cy = card_right - 48, year_y + 54
draw.ellipse([moon_cx - 18, moon_cy - 18, moon_cx + 18, moon_cy + 18], fill=(217, 119, 6, 255))
draw.ellipse([moon_cx - 10, moon_cy - 22, moon_cx + 20, moon_cy + 14], fill=(255, 254, 248, 255)) # cutout for crescent
draw.ellipse([moon_cx + 8, moon_cy - 10, moon_cx + 14, moon_cy - 4], fill=(245, 158, 11, 255))

# 8. Bottom Highlight Banner: "सण • उत्सव • पंचांग" Pill
banner_y1 = card_bottom - 60
banner_y2 = card_bottom - 12
banner_w = 330
b_left = (WIDTH - banner_w) // 2
b_right = b_left + banner_w

# Pill Background (Rich Gold with Maroon Border)
draw.rounded_rectangle([b_left, banner_y1, b_right, banner_y2], radius=18, fill=(255, 224, 102, 255), outline=(180, 20, 30, 255), width=2)
pill_text = "शुभ दिनदर्शिका २०२७"
p_bbox = draw.textbbox((0, 0), pill_text, font=font_banner)
p_w = p_bbox[2] - p_bbox[0]
draw.text(((WIDTH - p_w) // 2, banner_y1 + 8), pill_text, font=font_banner, fill=(140, 15, 25, 255))

# 9. Overall Glossy Sheen (Diagonal top-left glass highlight)
gloss = Image.new('RGBA', (WIDTH, HEIGHT), (0, 0, 0, 0))
gdraw = ImageDraw.Draw(gloss)
gdraw.polygon([(0, 0), (WIDTH, 0), (0, HEIGHT // 2)], fill=(255, 255, 255, 25))
img = Image.alpha_composite(img, gloss)

# 10. Save Outputs:
# A. Play Store 512x512 PNG
playstore_desktop = r'C:\Users\chede appliances\Desktop\playstore_icon_512x512.png'
playstore_root = r'D:\MyProjects\MarathiCalendar\playstore_icon_512x512.png'

img.save(playstore_desktop, format='PNG')
img.save(playstore_root, format='PNG')
print(f"Saved Play Store 512x512 icon to {playstore_desktop}")
print(f"Saved Play Store 512x512 icon to {playstore_root}")

# B. Android Mipmap densities
densities = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
    'mipmap-xxxhdpi': 192,
}

res_path = r'D:\MyProjects\MarathiCalendar\app\src\main\res'

for folder, sz in densities.items():
    fdir = os.path.join(res_path, folder)
    if os.path.exists(fdir):
        # Square launcher icon with rounded squircle
        icon_sq = img.resize((sz, sz), Image.Resampling.LANCZOS)
        icon_sq.save(os.path.join(fdir, 'ic_launcher.png'), format='PNG')

        # Round launcher icon
        mask = Image.new('L', (sz, sz), 0)
        mdraw = ImageDraw.Draw(mask)
        mdraw.ellipse([0, 0, sz, sz], fill=255)
        icon_rd = Image.new('RGBA', (sz, sz), (0, 0, 0, 0))
        icon_rd.paste(icon_sq, (0, 0), mask=mask)
        icon_rd.save(os.path.join(fdir, 'ic_launcher_round.png'), format='PNG')

print("SUCCESS: Generated and deployed all Android Mipmap densities!")
