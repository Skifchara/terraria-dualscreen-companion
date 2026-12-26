package com.terraduo.companion;

/**
 * The colour arithmetic of the game, kept free of Android classes so it can be tested on a PC (tests/java/.../ColorCheck.java).
 */
final class GameColors {
    private GameColors() { }

    /**
     * The colour the game multiplies its sky texture and surface scenery with, from the time of day (the same ramps as the game's
     * own SetBackColor). Used only when the mod does not report the live colour, which also knows the weather, biome and events.
     *
     * @param t how much of the day (or night) has passed, 0..1
     */
    static int daylight(boolean day, float t) {
        t = Math.max(0f, Math.min(1f, t));
        if (day) {
            if (t < 0.25f) return ramp(t / 0.25f, 230, 25, 220, 35, 220, 35);
            if (t > 0.85f) return ramp(1f - (t - 0.85f) / 0.15f, 200, 35, 85, 35, 135, 35);
            if (t > 0.7f) return ramp(1f - (t - 0.7f) / 0.15f, 20, 235, 135, 120, 85, 170);
            return 0xffffffff;
        }
        if (t < 0.5f) return ramp(1f - t / 0.5f, 30, 5, 30, 5, 30, 5);
        return ramp((t - 0.5f) / 0.5f, 20, 5, 30, 5, 30, 5);
    }

    private static int ramp(float p, int dr, int r, int dg, int g, int db, int b) {
        return rgb(Math.round(p * dr + r), Math.round(p * dg + g), Math.round(p * db + b));
    }

    static int rgb(int r, int g, int b) {
        return 0xff000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(int value) { return Math.max(0, Math.min(255, value)); }

    /**
     * One pixel of a sprite the game tints (Gel, slimes ...). The game draws it twice with premultiplied alpha: first faded by the
     * thing's transparency, then multiplied with its colour. The sum can be brighter than its coverage (a glow), which a plain bitmap
     * cannot hold, so the coverage is raised to fit: the colour stays exact.
     */
    static int tint(int pixel, int r, int g, int b, int a, int transparency) {
        float coverage = (pixel >>> 24) / 255f;
        if (coverage == 0) return 0;
        float under = (255 - clamp(transparency)) / 255f;
        float over = a / 255f;
        float outR = Math.min(1f, ((pixel >> 16) & 255) / 255f * (r / 255f + under * (1 - over)));
        float outG = Math.min(1f, ((pixel >> 8) & 255) / 255f * (g / 255f + under * (1 - over)));
        float outB = Math.min(1f, (pixel & 255) / 255f * (b / 255f + under * (1 - over)));
        float alpha = Math.max(over + under * (1 - over), Math.max(outR, Math.max(outG, outB)));
        if (alpha <= 0) return 0;
        return (Math.round(coverage * alpha * 255) << 24) | (Math.round(outR / alpha * 255) << 16)
            | (Math.round(outG / alpha * 255) << 8) | Math.round(outB / alpha * 255);
    }
}
