#!/usr/bin/env python3
"""Decode the game's own atlas pages and font glyph sheets from the user's installed Terraria APK.

Nothing produced here is committed or distributed: the output goes to ./assets-cache (gitignored) and, with --push,
to the companion's private folder on the user's own device.

  tools/venv/Scripts/python.exe tools/extract_assets.py [--apk base.apk] [--push] [--dbs Item,UI,Background]

Format (reverse-engineered from the shipped data, verified visually against in-game sprite rectangles):
  <Name>    Alpha8 texture: palette INDEX per pixel
  <Name>_A  Alpha8 texture: real alpha
  <Name>_P  RGBA texture 256 x N: palette rows; row 0 (top row as exported) is the default colouring,
            the other rows are recolour variants
Pages without a _P/_A pair are plain RGBA textures.
"""
import argparse
import os
import re
import subprocess
import sys
import zipfile

import UnityPy
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "assets-cache", "atlas")
ADB = os.environ.get("TERRADUO_ADB") or os.path.join(ROOT, "tools", "platform-tools", "adb.exe")
if not os.path.exists(ADB):
    ADB = "adb"   # fall back to adb from PATH
GAME = "com.and.games505.TerrariaPaid"
TLPRO = "com.pixelcurves.terlauncher"
BUNDLE = "assets/bin/Data/data.unity3d"
COMPANION = "com.terraduo.companion"
FONTS = {"mouse": "Mouse_Text_%d", "stack": "Item_Stack_%d"}
ATLAS_VERSION = 3   # bumped when the decoding changes; tools/install.py redoes the sprite step when the device has an older one


def pull_apk():
    """The installed APK with the game data: TL Pro's own copy when it has one (that is what runs), else the Google Play one."""
    target = os.path.join(ROOT, "assets-cache", "installed-base.apk")
    os.makedirs(os.path.dirname(target), exist_ok=True)
    for package in (TLPRO, GAME):
        listing = subprocess.run([ADB, "shell", "pm", "path", package], capture_output=True, text=True).stdout
        paths = [line.split(":", 1)[1].strip() for line in listing.splitlines() if line.startswith("package:")]
        # the data split first, so the other APKs are usually not copied at all
        for path in sorted(paths, key=lambda p: "terraria_assets" not in p):
            subprocess.check_call([ADB, "pull", path, target])
            with zipfile.ZipFile(target) as z:
                if BUNDLE in z.namelist():
                    return target
    sys.exit("No installed APK with the game data was found on the device")


def source_id(apk):
    """Which game data the pages come from; the app compares it with what is installed (SpriteExtractor.sourceId)."""
    with zipfile.ZipFile(apk) as z:
        info = z.getinfo(BUNDLE)
    return "%08x-%d" % (info.CRC, info.file_size)


def load_bundle(apk):
    with zipfile.ZipFile(apk) as z:
        data = z.read(BUNDLE)
    return UnityPy.load(data)


def collect(env):
    tex = {}
    for obj in env.objects:
        if obj.type.name == "Texture2D":
            t = obj.read()
            tex.setdefault(t.m_Name, []).append(t)
    return tex


def alpha_of(image):
    """Alpha8 textures are exported by UnityPy as RGBA with the data in the alpha channel."""
    return image.split()[3]


def compose(idx, alpha, palette):
    """Decode an indexed atlas page. The page is cut into 256x256 blocks; every block has its own palette row:
    row = block_y * columns + (columns - 1 - block_x)   (found by matching sprites against the game's own rendering;
    verified on the heart, mana crystal, wedding dress, top hat, zombie arm and ten more sprites)."""
    pal = palette.convert("RGBA")
    plane = alpha_of(idx.image).convert("L")
    width, height = plane.size
    columns = (width + 255) // 256
    rows = (height + 255) // 256
    out = Image.new("RGB", (width, height))
    for by in range(rows):
        for bx in range(columns):
            row = min(by * columns + (columns - 1 - bx), pal.size[1] - 1)
            flat = []
            for r, g, b, _ in pal.crop((0, row, 256, row + 1)).getdata():
                flat += [r, g, b]
            box = (bx * 256, by * 256, min(width, bx * 256 + 256), min(height, by * 256 + 256))
            block = plane.crop(box)
            block.putpalette(flat)
            out.paste(block.convert("RGB"), box[:2])
    rgba = out.convert("RGBA")
    rgba.putalpha(alpha_of(alpha.image))
    return rgba


def pages_of(tex, db):
    pattern = re.compile(r"^%s(\d+)$" % re.escape(db))
    for name in sorted(tex, key=lambda n: (len(n), n)):
        m = pattern.match(name)
        if m:
            yield int(m.group(1)), name


def extract_db(tex, db):
    count = 0
    for number, name in pages_of(tex, db):
        for base in tex[name]:
            w, h = base.m_Width, base.m_Height
            alpha = next((a for a in tex.get(name + "_A", []) if a.m_Width == w and a.m_Height == h), None)
            candidates = [p for p in tex.get(name + "_P", []) if p.m_Width == 256]
            # the palette belonging to this resolution tier has height h/32 (hi-res) or h/64 (low-res)
            # one palette row per 256x256 block (a 2048 page has 64 rows, a 1024 page 16, a 512 page 4, a 256 page 1)
            blocks = ((w + 255) // 256) * ((h + 255) // 256)
            pal = next((p for p in candidates if p.m_Height == blocks), None)                 or next((p for p in candidates if p.m_Height in (h // 32, h // 64)), candidates[0] if candidates else None)
            if alpha is None and pal is not None and db == "Buff":
                # the buff icons carry their own square frame and have no separate alpha page
                class _Opaque:
                    image = Image.new("RGBA", (w, h), (0, 0, 0, 255))
                image = compose(base, _Opaque, pal.image)
            elif alpha is not None and pal is not None:
                image = compose(base, alpha, pal.image)
            elif pal is not None and pal.m_Height == 1:
                # a page with one palette row and no alpha plane (the emote sheet, ...): index 0 is transparent
                index = alpha_of(base.image).convert("L")
                flat = []
                for r, g, b, _ in pal.image.convert("RGBA").getdata():
                    flat += [r, g, b]
                mask = index.point(lambda value: 0 if value == 0 else 255)
                index.putpalette(flat)
                image = index.convert("RGBA")
                image.putalpha(mask)
            elif pal is not None:
                # several palette rows and no alpha plane (most NPC pages): index 0 is transparent, the rest opaque
                mask = alpha_of(base.image).convert("L").point(lambda value: 0 if value == 0 else 255)
                holder = Image.new("RGBA", (w, h), (0, 0, 0, 0))
                holder.putalpha(mask)

                class _Mask:
                    image = holder
                image = compose(base, _Mask, pal.image)
            else:
                image = base.image.convert("RGBA")
            image.save(os.path.join(OUT, "%s%d_%d.png" % (db, number, w)))
            count += 1
    return count


def extract_fonts(tex):
    for key, pattern in FONTS.items():
        for n in range(1, 40):
            name = pattern % n + "_A"
            if name not in tex:
                if n > 1:
                    break
                continue
            t = max(tex[name], key=lambda x: x.m_Width)
            alpha = alpha_of(t.image)
            glyph = Image.new("RGBA", alpha.size, (255, 255, 255, 0))
            glyph.putalpha(alpha)
            glyph.save(os.path.join(OUT, "font_%s_%d.png" % (key, n - 1)))


def push():
    base = "/sdcard/Android/data/%s/files/atlas" % COMPANION
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    subprocess.check_call([ADB, "shell", "mkdir", "-p", base], env=env)
    names = sorted(os.listdir(OUT))
    for n in names:
        subprocess.check_call([ADB, "push", os.path.join(OUT, n), base + "/" + n], env=env,
                              stdout=subprocess.DEVNULL)
    print("pushed", len(names), "files to", base)


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--apk")
    ap.add_argument("--push", action="store_true")
    ap.add_argument("--dbs", default="Item,UI,Misc,Extra,Buff,Cursor,MiniMap,MapBG,Moon,Star,Sun,Gem,Coin,NPC")
    args = ap.parse_args()
    os.makedirs(OUT, exist_ok=True)
    apk = args.apk or pull_apk()
    tex = collect(load_bundle(apk))
    for db in args.dbs.split(","):
        print(db, extract_db(tex, db.strip()), "pages")
    extract_fonts(tex)
    with open(os.path.join(OUT, "atlas-source.txt"), "w") as handle:
        handle.write(source_id(apk))
    with open(os.path.join(OUT, "atlas-version.txt"), "w") as handle:
        handle.write(str(ATLAS_VERSION))
    print("done ->", OUT)
    if args.push:
        push()
