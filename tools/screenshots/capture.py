#!/usr/bin/env python3
"""Capture Hisn Al-Muslim screens on the CI emulator (light + dark).

Installs the debug APK, walks the bottom-navigation tabs and one reader
screen, and saves PNGs plus UI hierarchy dumps into evidence/.
Adapted from the screenshot setup in Star-Dust-0/OneDataMonitor.
"""
import os
import re
import subprocess
import sys
import time

PKG = "com.waqfdev.hisn_almuslim"
APK = os.environ.get("APK_PATH", "app-debug.apk")
OUT = "evidence"
os.makedirs(OUT, exist_ok=True)


def adb(*args, check=False):
    return subprocess.run(["adb", *args], capture_output=True, text=True, check=check)


def shell(*args):
    return adb("shell", *args).stdout


def tap(x, y):
    shell("input", "tap", str(int(x)), str(int(y)))
    time.sleep(1.2)


def dump_ui():
    shell("uiautomator", "dump", "/sdcard/ui.xml")
    return shell("cat", "/sdcard/ui.xml")


def find_text(xml, text, exact=False):
    """Center of the first node whose text/content-desc contains `text`."""
    for m in re.finditer(r'(?:text|content-desc)="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
        if (m.group(1) == text) if exact else (text in m.group(1)):
            x1, y1, x2, y2 = map(int, m.groups()[1:])
            return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def tap_text(text, fallback=None, exact=False):
    pos = find_text(dump_ui(), text, exact=exact)
    if pos:
        tap(*pos)
        return True
    if fallback:
        tap(*fallback)
        return True
    print(f"::warning::Text not found on screen: {text}")
    return False


def shot(name):
    path = f"{OUT}/{name}.png"
    with open(path, "wb") as f:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, check=False)
    with open(f"{OUT}/ui-{name}.xml", "w", encoding="utf-8") as f:
        f.write(dump_ui())
    print(f"captured {path} ({os.path.getsize(path)} bytes)")


def screen_size():
    m = re.search(r"(\d+)x(\d+)", shell("wm", "size"))
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2400)


def launch():
    shell("am", "force-stop", PKG)
    shell("monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    # Wait past the splash screen until the azkar list is actually shown.
    for _ in range(60):
        time.sleep(1)
        if find_text(dump_ui(), "ابحث في الأذكار"):
            break


def capture_pass(mode):
    w, h = screen_size()
    launch()
    shot(f"01-azkar-list-{mode}")

    # Open the first category in the list (reader screen), then go back.
    tap_text("فضل الذكر", fallback=(w // 2, int(h * 0.30)))
    time.sleep(1)
    shot(f"02-reader-{mode}")
    shell("input", "keyevent", "4")  # BACK
    time.sleep(1.2)

    # Scroll the list to evening azkar (category 28) and open it.
    for _ in range(14):
        if find_text(dump_ui(), "الْمَسَاءِ"):
            break
        shell("input", "swipe", str(w // 2), str(int(h * 0.80)),
              str(w // 2), str(int(h * 0.35)), "350")
        time.sleep(0.7)
    tap_text("الْمَسَاءِ", fallback=(w // 2, int(h * 0.5)))
    time.sleep(1)
    shot(f"02b-evening-{mode}")
    shell("input", "keyevent", "4")  # BACK
    time.sleep(1.2)
    # Back to top of the list for the tab captures.
    for _ in range(14):
        if find_text(dump_ui(), "فضل الذكر"):
            break
        shell("input", "swipe", str(w // 2), str(int(h * 0.35)),
              str(w // 2), str(int(h * 0.85)), "350")
        time.sleep(0.5)

    # Bottom navigation (RTL: first tab is on the right). Tap by label,
    # with proportional fallbacks along the bottom bar.
    tabs = [
        ("المفضلة", "03-favorites", 0.625),
        ("السبحة", "04-tasbeeh", 0.375),
        ("الإعدادات", "05-settings", 0.125),
        ("الأذكار", "06-azkar-list-again", 0.875),
    ]
    for label, name, frac in tabs:
        tap_text(label, fallback=(w * frac, h - 90), exact=True)
        shot(f"{name}-{mode}")
        if name == "05-settings":
            # Scroll settings to reveal the ornament picker section.
            shell("input", "swipe", str(w // 2), str(int(h * 0.75)),
                  str(w // 2), str(int(h * 0.30)), "400")
            time.sleep(1)
            shot(f"05b-settings-ornaments-{mode}")


def main():
    print(adb("install", "-r", APK).stdout)
    shell("cmd", "uimode", "night", "no")
    time.sleep(1)
    capture_pass("light")
    shell("cmd", "uimode", "night", "yes")
    shell("settings", "put", "secure", "ui_night_mode", "2")
    time.sleep(2)
    capture_pass("dark")
    shell("cmd", "uimode", "night", "no")

    pngs = [f for f in os.listdir(OUT) if f.endswith(".png")]
    print(f"total screenshots: {len(pngs)}")
    if len(pngs) < 8:
        print("::error::Too few screenshots captured")
        sys.exit(1)


if __name__ == "__main__":
    main()
