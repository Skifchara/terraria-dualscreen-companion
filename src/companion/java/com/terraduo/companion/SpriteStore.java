package com.terraduo.companion;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapRegionDecoder;
import android.graphics.Rect;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Game sprites, taken from the game's own atlas pages. The running game (through the TL Pro mod) says where a sprite
 * lives (database, page, rectangle); the page images were decoded from the player's own installation on a PC
 * (tools/extract_assets.py) and pushed to this app's private folder. Crops are cached; nothing is bundled with the app.
 * Keys: "item:3507", "ui:Heart", "background:7", "buff:3", "npchead:5".
 *
 * Nothing here touches the disk or the atlas on the UI thread: a lookup that misses just schedules the work on a
 * background thread, and {@link #warm} lets the UI ask for sprites before they are drawn.
 */
final class SpriteStore {
    private static final int BATCH = 24;

    /** Counts re-decodings of the atlas; an open store that sees a new number drops everything it holds. */
    private static volatile int generation;

    private final File filesDir;
    private volatile File cacheDir;
    private int seenGeneration;
    private final File atlasDir;
    private final BitmapCache memory = new BitmapCache(110 * 1024 * 1024);
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final ArrayDeque<String> queue = new ArrayDeque<>();
    private final Set<String> known = new HashSet<>();     // waiting for the mod or for a crop
    private final Set<String> loading = new HashSet<>();   // being read from the cache folder
    private final Map<String, Long> retryAt = new HashMap<>();
    private final Map<String, BitmapRegionDecoder> decoders = new HashMap<>();   // io thread only
    private final ArrayList<String> inFlight = new ArrayList<>();
    private volatile int revision;

    SpriteStore(Context context) {
        filesDir = context.getFilesDir();
        File external = context.getExternalFilesDir(null);
        atlasDir = external == null ? null : new File(external, "atlas");
        seenGeneration = generation;
        openCache();
        io.execute(this::deleteStaleCaches);
    }

    /** The atlas pages were decoded again: every open store starts over. */
    static void invalidate() { generation++; }

    /** A one-line marker file of the atlas folder, or "" when it is missing. */
    static String marker(File atlas, String name) {
        File file = atlas == null ? null : new File(atlas, name);
        if (file == null || !file.isFile()) return "";
        try (java.io.InputStream in = new java.io.FileInputStream(file)) {
            byte[] data = new byte[64];
            int n = in.read(data);
            return n <= 0 ? "" : new String(data, 0, n, "US-ASCII").trim();
        } catch (IOException error) {
            return "";
        }
    }

    /** Crops are kept per crop rules (the number) and per game data they were cut from, so an old crop can never be mixed in. */
    private void openCache() {
        cacheDir = new File(filesDir, "sprites12_" + marker(atlasDir, "atlas-source.txt").replaceAll("[^0-9a-f-]", ""));
        //noinspection ResultOfMethodCallIgnored
        cacheDir.mkdirs();
    }

    private void deleteStaleCaches() {
        File[] stale = filesDir.listFiles(file -> file.isDirectory() && file.getName().startsWith("sprites")
            && !file.getName().equals(cacheDir.getName()));
        if (stale != null) for (File folder : stale) deleteTree(folder);
    }

    private synchronized void checkGeneration() {
        if (seenGeneration == generation) return;
        seenGeneration = generation;
        // on the io thread, so that loads already queued cannot put an old picture back afterwards
        io.execute(() -> {
            for (BitmapRegionDecoder decoder : decoders.values()) decoder.recycle();
            decoders.clear();
            deleteTree(cacheDir);
            openCache();
            deleteStaleCaches();
            synchronized (this) {
                memory.clear();
                missingBackgrounds.clear();
                retryAt.clear();
                revision++;
            }
        });
    }

    private static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private long pagesCheckedAt;
    private int pagesCount;

    /** How many decoded atlas pages the app can see (0 means the PC step of the installation has not been done). */
    synchronized int atlasPages() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - pagesCheckedAt > 5000 && atlasDir != null) {
            pagesCheckedAt = now;
            String[] names = atlasDir.list((dir, name) -> name.endsWith(".png"));
            pagesCount = names == null ? 0 : names.length;
        }
        return pagesCount;
    }

    /** Bumped every time a new sprite arrives so the UI knows to repaint. */
    int revision() { return revision; }

    /** Ask for a sprite ahead of time; the result is only used by later {@link #get} calls. */
    void warm(String key) { get(key); }

    /** @return the sprite, or null while it is being loaded (that starts automatically). */
    Bitmap get(String key) {
        if (seenGeneration != generation) checkGeneration();
        Bitmap cached = memory.get(key);
        if (cached != null) return cached;
        synchronized (this) {
            if (known.contains(key) || loading.contains(key)) return null;
            Long retry = retryAt.get(key);
            if (retry != null && retry >= android.os.SystemClock.uptimeMillis()) return null;
            loading.add(key);
        }
        io.execute(() -> loadFromCache(key));
        return null;
    }

    private final Set<String> missingBackgrounds = new HashSet<>();

    /** A whole background layer rebuilt from the game's tile atlas (tools/extract_backgrounds.py); null until loaded. */
    Bitmap background(int id, boolean underworld) {
        String name = (underworld ? "underworld_" : "bg_") + id;
        String key = "bgfile:" + name;
        Bitmap cached = memory.get(key);
        if (cached != null) return cached;
        synchronized (this) {
            if (loading.contains(key) || missingBackgrounds.contains(key) || atlasDir == null) return null;
            loading.add(key);
        }
        io.execute(() -> {
            File file = new File(new File(atlasDir, "backgrounds"), name + ".png");
            Bitmap loaded = file.isFile() ? BitmapFactory.decodeFile(file.getPath()) : null;
            synchronized (this) {
                loading.remove(key);
                if (loaded != null) {
                    memory.put(key, loaded);
                    revision++;
                } else {
                    missingBackgrounds.add(key);
                }
            }
        });
        return null;
    }

    private void loadFromCache(String key) {
        Bitmap loaded = null;
        File file = file(key);
        if (file.isFile()) loaded = BitmapFactory.decodeFile(file.getPath());
        synchronized (this) {
            loading.remove(key);
            if (loaded != null) {
                memory.put(key, loaded);
                revision++;
            } else {
                known.add(key);
                queue.add(key);
            }
        }
    }

    /** Sprites that are neither cached nor requested yet. */
    synchronized int backlog() { return queue.size() + loading.size(); }

    /** The next "entries" request for the mod (several sprites at once), or null when nothing is pending. */
    synchronized JSONObject nextRequest() {
        if (!inFlight.isEmpty() || queue.isEmpty()) return null;
        JSONArray items = new JSONArray();
        while (!queue.isEmpty() && inFlight.size() < BATCH) {
            String key = queue.poll();
            int colon = key.indexOf(':');
            String kind = key.substring(0, colon);
            String value = key.substring(colon + 1);
            JSONObject item = new JSONObject();
            Json.put(item, "kind", kind);
            if (kind.equals("ui")) Json.put(item, "name", value);
            else Json.put(item, "id", Integer.parseInt(value));
            items.put(item);
            inFlight.add(key);
        }
        JSONObject request = new JSONObject();
        Json.put(request, "op", "entries");
        Json.put(request, "items", items);
        return request;
    }

    void deliver(JSONObject response) {
        final JSONArray list = response.optJSONArray("entries");
        final ArrayList<String> keys;
        synchronized (this) {
            keys = new ArrayList<>(inFlight);
            inFlight.clear();
        }
        io.execute(() -> {
            for (int index = 0; index < keys.size(); index++) {
                String key = keys.get(index);
                JSONObject entry = list == null ? null : list.optJSONObject(index);
                Bitmap bitmap = null;
                if (entry != null && !entry.has("error")) bitmap = crop(entry);
                if (bitmap == null) {
                    synchronized (this) {
                        known.remove(key);
                        retryAt.put(key, android.os.SystemClock.uptimeMillis() + 20_000);
                    }
                    continue;
                }
                try (FileOutputStream out = new FileOutputStream(file(key))) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (IOException ignored) {
                    // the in-memory copy still works
                }
                synchronized (this) {
                    memory.put(key, bitmap);
                    known.remove(key);
                    revision++;
                }
            }
        });
    }

    synchronized void abandonInFlight() {
        for (String key : inFlight) known.remove(key);
        inFlight.clear();
    }

    private Bitmap crop(JSONObject entry) {
        if (atlasDir == null) return null;
        String name = entry.optString("db") + (entry.optInt("page") + 1) + "_" + entry.optInt("pw") + ".png";
        File page = new File(atlasDir, name);
        if (!page.isFile()) return null;
        int width = entry.optInt("sw", entry.optInt("w"));
        int height = entry.optInt("sh", entry.optInt("h")) / Math.max(1, entry.optInt("frames", 1));
        int x = entry.optInt("x");
        int y = entry.optInt("y");
        try {
            BitmapRegionDecoder decoder = decoders.get(name);
            if (decoder == null) {
                decoder = BitmapRegionDecoder.newInstance(page.getPath(), false);
                decoders.put(name, decoder);
            }
            JSONObject tile = entry.optJSONObject("tile");
            if (tile != null) {
                Bitmap stitched = stitch(decoder, tile, width, height, x, y);
                JSONArray tintArray = entry.optJSONArray("tint");
                return tintArray == null || stitched == null ? stitched : tinted(stitched, tintArray);
            }
            if (x < 0 || y < 0 || x + width > decoder.getWidth() || y + height > decoder.getHeight()) return null;
            Bitmap region = decoder.decodeRegion(new Rect(x, y, x + width, y + height), null);
            JSONArray tint = entry.optJSONArray("tint");
            return tint == null || region == null ? region : tinted(region, tint);
        } catch (IOException | IllegalArgumentException error) {
            return null;
        }
    }

    /** The first frame of a sprite the atlas stores as separate (optionally trimmed) pieces, put back together. */
    private static Bitmap stitch(BitmapRegionDecoder decoder, JSONObject tile, int width, int height, int originX, int originY) {
        JSONArray data = tile.optJSONArray("data");
        if (data == null || width <= 0 || height <= 0) return null;
        int tw = tile.optInt("tw");
        int th = tile.optInt("th");
        int columns = Math.max(1, tile.optInt("columns", 1));
        boolean trim = tile.optBoolean("trim");
        int stride = trim ? 6 : 4;
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(out);
        for (int index = 0; (index + 1) * stride <= data.length(); index++) {
            int base = index * stride;
            int ox = trim ? data.optInt(base) : 0;
            int oy = trim ? data.optInt(base + 1) : 0;
            int x0 = originX + data.optInt(base + stride - 4);
            int y0 = originY + data.optInt(base + stride - 3);
            int x1 = originX + data.optInt(base + stride - 2);
            int y1 = originY + data.optInt(base + stride - 1);
            if (x1 <= x0 || y1 <= y0 || x0 < 0 || y0 < 0 || x1 > decoder.getWidth() || y1 > decoder.getHeight()) continue;
            Bitmap piece = decoder.decodeRegion(new Rect(x0, y0, x1, y1), null);
            if (piece != null) canvas.drawBitmap(piece, (index % columns) * tw - ox, (index / columns) * th - oy, null);
        }
        return out;
    }

    /** The game draws such items (Gel...) from a grey sprite, tinted with the item's colour; do the same once. */
    private static Bitmap tinted(Bitmap source, JSONArray tint) {
        Bitmap out = source.copy(Bitmap.Config.ARGB_8888, true);
        int[] pixels = new int[out.getWidth() * out.getHeight()];
        out.getPixels(pixels, 0, out.getWidth(), 0, 0, out.getWidth(), out.getHeight());
        for (int index = 0; index < pixels.length; index++) {
            pixels[index] = GameColors.tint(pixels[index], tint.optInt(0), tint.optInt(1), tint.optInt(2), tint.optInt(3), tint.optInt(4));
        }
        out.setPixels(pixels, 0, out.getWidth(), 0, 0, out.getWidth(), out.getHeight());
        return out;
    }

    private File file(String key) {
        return new File(cacheDir, key.replace(':', '_') + ".png");
    }
}
