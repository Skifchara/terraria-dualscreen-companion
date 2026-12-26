package com.terraduo.companion;

/** Checks the colour arithmetic against values worked out by hand from the game's formulas. */
public final class ColorCheck {
    private static int failures;

    private static void same(String what, int expected, int actual) {
        for (int shift = 0; shift < 32; shift += 8) {
            if (Math.abs(((expected >>> shift) & 255) - ((actual >>> shift) & 255)) > 1) {
                failures++;
                System.out.println(String.format("FAIL %s: expected %08x, got %08x", what, expected, actual));
                return;
            }
        }
    }

    public static void main(String[] args) {
        same("dawn", GameColors.rgb(25, 35, 35), GameColors.daylight(true, 0f));
        same("noon", 0xffffffff, GameColors.daylight(true, 0.5f));
        same("late afternoon", GameColors.rgb(235, 120, 170), GameColors.daylight(true, 0.85f));
        same("dusk", GameColors.rgb(35, 35, 35), GameColors.daylight(true, 1f));
        same("nightfall", GameColors.rgb(35, 35, 35), GameColors.daylight(false, 0f));
        same("midnight", GameColors.rgb(5, 5, 5), GameColors.daylight(false, 0.5f));
        same("before dawn", GameColors.rgb(25, 35, 35), GameColors.daylight(false, 1f));
        // no jump anywhere in the day, or between day and night
        int before = GameColors.daylight(true, 0f);
        for (int step = 1; step <= 2000; step++) {
            int now = GameColors.daylight(step <= 1000, step <= 1000 ? step / 1000f : (step - 1000) / 1000f);
            for (int shift = 0; shift < 24; shift += 8) {
                if (Math.abs(((now >> shift) & 255) - ((before >> shift) & 255)) > 3) {
                    failures++;
                    System.out.println("FAIL jump at step " + step);
                }
            }
            before = now;
        }
        // Gel: colour 0,80,255,100 and transparency 175 over a white pixel -> 0.19, 0.50, 1 with full coverage
        same("gel", 0xff318100, GameColors.tint(0xffffffff, 0, 80, 255, 100, 175) & 0xffffff00);
        same("gel blue", 0xff, GameColors.tint(0xffffffff, 0, 80, 255, 100, 175) & 0xff);
        same("black stays black", 0, GameColors.tint(0xff000000, 0, 80, 255, 100, 175) & 0xffffff);
        same("empty stays empty", 0, GameColors.tint(0x00ffffff, 0, 80, 255, 100, 175));
        same("opaque colour", 0xffff0000, GameColors.tint(0xffffffff, 255, 0, 0, 255, 0));
        System.out.println(failures == 0 ? "colours OK" : failures + " failures");
        System.exit(failures == 0 ? 0 : 1);
    }
}
