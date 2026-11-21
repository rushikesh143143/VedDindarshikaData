import math
import struct
import zlib
import os

width = 500
height = 500

pixels = bytearray(height * (width * 4 + 1))

def set_pixel(x, y, r, g, b, a=255):
    if 0 <= x < width and 0 <= y < height:
        idx = y * (width * 4 + 1) + 1 + x * 4
        old_a = pixels[idx + 3]
        if old_a == 0 or a == 255:
            pixels[idx] = r
            pixels[idx + 1] = g
            pixels[idx + 2] = b
            pixels[idx + 3] = a
        else:
            alpha = a / 255.0
            inv = 1.0 - alpha
            pixels[idx] = int(r * alpha + pixels[idx] * inv)
            pixels[idx + 1] = int(g * alpha + pixels[idx + 1] * inv)
            pixels[idx + 2] = int(b * alpha + pixels[idx + 2] * inv)
            pixels[idx + 3] = max(old_a, a)

cx, cy = 250, 230

# 1. Background: Deep Royal Maroon with Radial Gradient
for y in range(height):
    for x in range(width):
        dx = x - cx
        dy = y - cy
        dist = math.sqrt(dx * dx + dy * dy)
        t = min(dist / 300.0, 1.0)
        r = int(140 * (1.0 - t * 0.5))
        g = int(5 * (1.0 - t))
        b = int(15 * (1.0 - t))
        set_pixel(x, y, r, g, b, 255)

# 2. Outer Ornate Golden Rings
for y in range(height):
    for x in range(width):
        dist = math.hypot(x - cx, y - cy)
        if 228 <= dist <= 234:
            set_pixel(x, y, 255, 215, 0, 240)
        elif 218 <= dist <= 221:
            set_pixel(x, y, 255, 235, 120, 200)

# 3. 24 Radiant Sun Rays
for i in range(24):
    angle = i * (2 * math.pi / 24)
    r_start = 125
    r_end = 205 if (i % 2 == 0) else 185
    num_steps = 150
    thickness = 3 if (i % 2 == 0) else 2
    for step in range(num_steps):
        r_cur = r_start + (r_end - r_start) * (step / num_steps)
        rx = cx + math.cos(angle) * r_cur
        ry = cy + math.sin(angle) * r_cur
        for tx in range(-thickness, thickness + 1):
            for ty in range(-thickness, thickness + 1):
                if tx*tx + ty*ty <= thickness*thickness:
                    set_pixel(int(rx + tx), int(ry + ty), 255, 215, 0, 230)

# 4. Central Sun Medallion Disc
for y in range(height):
    for x in range(width):
        dist = math.hypot(x - cx, y - cy)
        if dist <= 122:
            t = dist / 122.0
            gr = int(255 - t * 20)
            gg = int(251 - t * 50)
            gb = int(235 - t * 120)
            set_pixel(x, y, gr, gg, gb, 255)
        if 118 <= dist <= 122:
            set_pixel(x, y, 217, 119, 6, 255)
        elif 108 <= dist <= 110:
            set_pixel(x, y, 255, 215, 0, 200)

# 5. Sacred Om Curves
def draw_brush(px, py, radius, cr=128, cg=0, cb=0):
    for dx in range(-radius, radius + 1):
        for dy in range(-radius, radius + 1):
            if dx*dx + dy*dy <= radius*radius:
                set_pixel(int(px + dx), int(py + dy), cr, cg, cb, 255)

for deg in range(40, 220):
    rad = math.radians(deg)
    px = cx - 15 + math.cos(rad) * 32
    py = cy - 25 - math.sin(rad) * 28
    draw_brush(px, py, 6)

for deg in range(-45, 180):
    rad = math.radians(deg)
    px = cx - 12 + math.cos(rad) * 42
    py = cy + 24 + math.sin(rad) * 36
    draw_brush(px, py, 7)

for t in range(100):
    prog = t / 100.0
    px = cx + 18 + prog * 55
    py = cy + 10 - math.sin(prog * math.pi) * 35 + prog * 10
    draw_brush(px, py, 6)

for deg in range(30, 150):
    rad = math.radians(deg)
    px = cx + 42 + math.cos(rad) * 20
    py = cy - 48 + math.sin(rad) * 14
    draw_brush(px, py, 4)

draw_brush(cx + 42, cy - 64, 8)

# 6. Bottom Banner
for y in range(410, 475):
    for x in range(50, 450):
        in_pill = False
        if x < 85:
            in_pill = (math.hypot(x - 85, y - 442) <= 32)
        elif x > 415:
            in_pill = (math.hypot(x - 415, y - 442) <= 32)
        else:
            in_pill = (410 <= y <= 475)

        if in_pill:
            set_pixel(x, y, 255, 215, 0, 245)
            if y == 410 or y == 474 or (x in (50, 449)):
                set_pixel(x, y, 255, 255, 255, 255)

def save_scaled_png(out_path, target_size, make_round=False):
    scaled = bytearray(target_size * (target_size * 4 + 1))
    scale = width / float(target_size)
    rcx, rcy = target_size / 2.0, target_size / 2.0
    max_r = target_size / 2.0
    for sy in range(target_size):
        for sx in range(target_size):
            if make_round and math.hypot(sx - rcx, sy - rcy) > max_r:
                continue
            src_x = min(int(sx * scale), width - 1)
            src_y = min(int(sy * scale), height - 1)
            src_idx = src_y * (width * 4 + 1) + 1 + src_x * 4
            dst_idx = sy * (target_size * 4 + 1) + 1 + sx * 4
            scaled[dst_idx] = pixels[src_idx]
            scaled[dst_idx + 1] = pixels[src_idx + 1]
            scaled[dst_idx + 2] = pixels[src_idx + 2]
            scaled[dst_idx + 3] = pixels[src_idx + 3]

    header = b'\x89PNG\r\n\x1a\n'
    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data) & 0xffffffff)
    ihdr = chunk(b'IHDR', struct.pack('>IIBBBBB', target_size, target_size, 8, 6, 0, 0, 0))
    idat = chunk(b'IDAT', zlib.compress(bytes(scaled), 9))
    iend = chunk(b'IEND', b'')
    with open(out_path, 'wb') as f:
        f.write(header + ihdr + idat + iend)

# Save 500x500 to Desktop and Project Root
save_scaled_png(r'C:\Users\chede appliances\Desktop\app_logo_500x500.png', 500)
save_scaled_png(r'D:\MyProjects\MarathiCalendar\app_logo_500x500.png', 500)

# Save to Android mipmap folders
sizes = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
    'mipmap-xxxhdpi': 192
}

res_dir = r'D:\MyProjects\MarathiCalendar\app\src\main\res'
for folder, sz in sizes.items():
    fdir = os.path.join(res_dir, folder)
    if os.path.exists(fdir):
        save_scaled_png(os.path.join(fdir, 'ic_launcher.png'), sz, False)
        save_scaled_png(os.path.join(fdir, 'ic_launcher_round.png'), sz, True)
        # remove old webp if present
        for old in ['ic_launcher.webp', 'ic_launcher_round.webp']:
            old_p = os.path.join(fdir, old)
            if os.path.exists(old_p):
                try:
                    os.remove(old_p)
                except:
                    pass

print("SUCCESS: Generated 500x500 and all mipmap density icons!")
