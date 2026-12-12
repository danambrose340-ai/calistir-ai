#!/usr/bin/env python3
"""Builds the vertical 12 s ad and poster from the real screen goldens."""
import math
import pathlib

from PIL import Image, ImageDraw, ImageFont

W, H, FPS, SECONDS = 1080, 1920, 24, 12
FRAMES = W, H, FPS, SECONDS
INK = (7, 9, 10)
TEXT = (237, 241, 242)
DIM = (154, 165, 168)
CYAN = (0, 229, 255)
AMBER = (255, 176, 32)
CRIMSON = (255, 59, 48)
MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"
MONO_R = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"

root = pathlib.Path(__file__).parent
screens = sorted((root / "screens").glob("*.png"))
out = root / "ad" / "frames"
out.mkdir(parents=True, exist_ok=True)

f_brand = ImageFont.truetype(MONO, 92)
f_brand_s = ImageFont.truetype(MONO, 40)
f_cap = ImageFont.truetype(MONO, 44)
f_sub = ImageFont.truetype(MONO_R, 30)
f_tag = ImageFont.truetype(MONO, 26)

SCENES = [
    (0.0, 2.0, None, "CALISTIR AI", "THE DEAL DESK THAT RUNS FROM YOUR CAR"),
    (2.0, 3.9, "00-lock", "UNLOCK IN THREE WAYS", "real · decoy · duress"),
    (3.9, 6.0, "01-deck", "ONE DECK", "every channel, one approval queue"),
    (6.0, 8.2, "03-thread", "IN YOUR VOICE", "clamped by your physical state"),
    (8.2, 10.2, "04-corridor", "THE NIGHT, PREVIEWED", "corridor brief, live off-brief stops"),
    (10.2, 11.2, "06-map", "NO SIGNAL? STILL DRAWS", "WIRE is geometry, not imagery"),
    (11.2, 12.0, None, "NOTHING IN PLAINTEXT", "sideload it. own the desk."),
]


def scanlines(draw):
    for y in range(0, H, 6):
        draw.line([(0, y), (W, y)], fill=(255, 255, 255, 10), width=1)


def brackets(draw, inset=48, arm=64, colour=CYAN, w=4):
    for (x, y, dx, dy) in ((inset, inset, 1, 1), (W - inset, inset, -1, 1),
                           (inset, H - inset, 1, -1), (W - inset, H - inset, -1, -1)):
        draw.line([(x, y), (x + arm * dx, y)], fill=colour, width=w)
        draw.line([(x, y), (x, y + arm * dy)], fill=colour, width=w)


def ease(t):
    return 1 - (1 - t) ** 3


def frame(i):
    t = i / FPS
    img = Image.new("RGB", (W, H), INK)
    draw = ImageDraw.Draw(img, "RGBA")
    scanlines(draw)

    for start, end, shot, title, sub in SCENES:
        if not (start <= t < end):
            continue
        local = (t - start) / (end - start)
        a = ease(min(1, local / 0.18))
        b = ease(min(1, (1 - local) / 0.18))
        alpha = int(255 * min(a, b))

        if shot:
            art = Image.open(root / "screens" / f"{shot}.png").convert("RGB")
            target_h = 980
            art = art.resize((int(art.width * target_h / art.height), target_h))
            cw = min(art.width, 760)
            art = art.crop(((art.width - cw) // 2, 0, (art.width - cw) // 2 + cw, target_h))
            art_x = (W - art.width) // 2
            art_y = 420 - int(24 * (1 - a))
            shadow = Image.new("RGB", art.size, (0, 0, 0))
            img.paste(shadow, (art_x + 6, art_y + 6))
            img.paste(art, (art_x, art_y))
            brackets(draw, inset=art_x - 26, arm=34, colour=DIM, w=2)
            draw.rectangle([art_x, art_y + target_h, art_x + art.width, art_y + target_h + 6], fill=CYAN)

        overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        od = ImageDraw.Draw(overlay)
        od.rectangle([0, 0, W, 66], fill=(7, 9, 10, 200))
        od.text((48, 20), "CALISTIR", font=f_tag, fill=CYAN + (alpha,))
        od.text((48 + 210, 20), "AI", font=f_tag, fill=DIM + (alpha,))

        cap_y = 1462
        od.text((56, cap_y), title, font=f_cap, fill=TEXT + (alpha,))
        od.text((56, cap_y + 66), sub, font=f_sub, fill=DIM + (alpha,))
        od.line([(56, cap_y + 120), (56 + 120, cap_y + 120)], fill=AMBER + (alpha,), width=3)
        img.paste(Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB"), (0, 0))

    if t < 2.0:
        overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        od = ImageDraw.Draw(overlay)
        a = int(255 * ease(min(1, t / 0.6)))
        od.text((64, 820), "CALISTIR", font=f_brand, fill=TEXT + (a,))
        od.text((64 + 520, 868), "AI", font=f_brand_s, fill=DIM + (a,))
        od.line([(64, 950), (64 + 240, 950)], fill=CYAN + (a,), width=4)
        od.text((64, 990), "THE DEAL DESK THAT RUNS FROM YOUR CAR", font=f_tag, fill=DIM + (a,))
        brackets(od, colour=AMBER + (a,))
        img.paste(Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB"), (0, 0))
        if t > 1.45:
            fade = int(255 * (t - 1.6) / 0.6)
            img.paste(Image.new("RGB", (W, H), INK), (0, 0), Image.new("L", (W, H), fade))

    if t >= 11.2:
        overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        od = ImageDraw.Draw(overlay)
        a = int(255 * ease(min(1, (t - 11.2) / 0.5)))
        od.text((64, 760), "C A L I S T I R   A I", font=f_brand_s, fill=DIM + (a,))
        od.text((64, 830), "OWN THE DESK", font=f_brand, fill=TEXT + (a,))
        od.text((64, 950), "sideload · offline map · no plaintext", font=f_sub, fill=DIM + (a,))
        od.line([(64, 1030), (64 + 300, 1030)], fill=CRIMSON + (a,), width=4)
        brackets(od, colour=CYAN + (a,))
        img.paste(Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB"), (0, 0))

    return img


total = FPS * SECONDS
for i in range(total):
    frame(i).save(out / f"{i:04d}.png")

poster = frame(int(9.0 * FPS))
poster.save(root / "ad" / "poster-1080x1920.png")
print("frames", total)
