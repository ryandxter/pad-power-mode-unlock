#!/usr/bin/env python3
"""Generate the Pad Power Mode Unlock icon: a battery with a lightning bolt
and an upward arrow (performance), drawn vector-style at 4x and downscaled.
Not a placeholder: custom composition, gradient background, brand colors."""
from PIL import Image, ImageDraw

S = 4  # supersample
W = 432 * S

img = Image.new("RGBA", (W, W), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# --- background: vertical gradient in a rounded square ---
top = (13, 27, 62)      # deep navy
bottom = (16, 92, 74)   # deep teal-green
grad = Image.new("RGBA", (1, W))
for y in range(W):
    t = y / W
    grad.putpixel((0, y), tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,))
grad = grad.resize((W, W))
mask = Image.new("L", (W, W), 0)
md = ImageDraw.Draw(mask)
r = int(W * 0.22)
md.rounded_rectangle([0, 0, W - 1, W - 1], radius=r, fill=255)
img.paste(grad, (0, 0), mask)
d = ImageDraw.Draw(img)

# --- battery outline (centered, slightly above middle) ---
bx0, by0, bx1, by1 = int(W*0.20), int(W*0.30), int(W*0.74), int(W*0.62)
lw = int(W * 0.028)
d.rounded_rectangle([bx0, by0, bx1, by1], radius=int(W*0.045),
                    outline=(255, 255, 255, 255), width=lw)
# battery cap
capw, caph = int(W*0.045), int(W*0.13)
cx0 = bx1 + int(W*0.018)
cy0 = by0 + (by1 - by0 - caph) // 2
d.rounded_rectangle([cx0, cy0, cx0 + capw, cy0 + caph], radius=int(W*0.02),
                    fill=(255, 255, 255, 255))
# charge fill (about 70%)
fx0, fy0 = bx0 + int(W*0.035), by0 + int(W*0.035)
fx1, fy1 = bx0 + int((bx1 - bx0) * 0.68), by1 - int(W*0.035)
d.rounded_rectangle([fx0, fy0, fx1, fy1], radius=int(W*0.03),
                    fill=(74, 222, 128, 255))  # green

# --- lightning bolt over the battery ---
bolt = [
    (0.545, 0.335), (0.415, 0.545), (0.475, 0.545),
    (0.435, 0.685), (0.60, 0.455), (0.535, 0.455),
]
pts = [(int(x * W), int(y * W)) for x, y in bolt]
d.polygon(pts, fill=(250, 204, 21, 255))  # amber bolt

# --- up arrow (performance) bottom-right ---
ax, ay = int(W*0.70), int(W*0.70)
al = int(W*0.16)
d.line([ax, ay + al, ax, ay], fill=(255, 255, 255, 255), width=int(W*0.03))
d.polygon([(ax - int(W*0.055), ay + int(W*0.05)),
           (ax + int(W*0.055), ay + int(W*0.05)),
           (ax, ay - int(W*0.045))], fill=(255, 255, 255, 255))

img = img.resize((432, 432), Image.LANCZOS)
img.save("/tmp/icon_master.png")

import os
base = os.path.expanduser("~/workspace/pad-power-mode-unlock/app/src/main/res")
for name, size in [("mipmap-mdpi", 48), ("mipmap-hdpi", 72), ("mipmap-xhdpi", 96),
                   ("mipmap-xxhdpi", 144), ("mipmap-xxxhdpi", 192)]:
    os.makedirs(f"{base}/{name}", exist_ok=True)
    img.resize((size, size), Image.LANCZOS).save(f"{base}/{name}/ic_launcher.png")
print("icon written")
