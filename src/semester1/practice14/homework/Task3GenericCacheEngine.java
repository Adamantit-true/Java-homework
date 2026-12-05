package semester1.practice14.homework;

import java.util.LinkedHashMap;
import java.util.Map;

abstract class MediaAsset {
    private final String assetId;
    private final String title;
    private final double sizeMb;

    public MediaAsset(String assetId, String title, double sizeMb) {
        this.assetId = assetId;
        this.title = title;
        this.sizeMb = sizeMb;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getTitle() {
        return title;
    }

    public double getSizeMb() {
        return sizeMb;
    }

    public abstract String getMediaType();

    public abstract String getPlaybackInfo();
}

class VideoClip extends MediaAsset {
    private final String resolution;
    private final int durationSec;

    public VideoClip(String assetId, String title, double sizeMb, String resolution, int durationSec) {
        super(assetId, title, sizeMb);
        this.resolution = resolution;
        this.durationSec = durationSec;
    }

    public String getResolution() {
        return resolution;
    }

    public int getDurationSec() {
        return durationSec;
    }

    @Override
    public String getMediaType() {
        return "VIDEO";
    }

    @Override
    public String getPlaybackInfo() {
        return "Якість: " + resolution + ", " + durationSec + " сек";
    }
}

class AudioTrack extends MediaAsset {
    private final int bitrateKbps;
    private final String artist;

    public AudioTrack(String assetId, String title, double sizeMb, int bitrateKbps, String artist) {
        super(assetId, title, sizeMb);
        this.bitrateKbps = bitrateKbps;
        this.artist = artist;
    }

    public int getBitrateKbps() {
        return bitrateKbps;
    }

    public String getArtist() {
        return artist;
    }

    @Override
    public String getMediaType() {
        return "AUDIO";
    }

    @Override
    public String getPlaybackInfo() {
        return "Виконавець: " + artist + ", " + bitrateKbps + " kbps";
    }
}

class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int maxCapacity;
    private int hits = 0;
    private int misses = 0;
    private int evictions = 0;

    public LruCache(int maxCapacity) {
        super(maxCapacity, 0.75f, true);
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("maxCapacity має бути більше 0");
        }
        this.maxCapacity = maxCapacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        if (size() > maxCapacity) {
            evictions++;
            String title = "";
            if (eldest.getValue() instanceof MediaAsset) {
                title = " (" + ((MediaAsset) eldest.getValue()).getTitle() + ")";
            }
            System.out.println("  ♻️ [EVICT #" + evictions + "] Кеш переповнено (> " + maxCapacity
                    + ")! Витіснено найдавніший елемент: " + eldest.getKey() + title);
            return true;
        }
        return false;
    }

    public V fetch(K key) {
        V value = super.get(key);
        if (value != null) {
            hits++;
        } else {
            misses++;
        }
        return value;
    }

    public double getHitRate() {
        return (hits + misses == 0) ? 0.0 : (hits * 100.0) / (hits + misses);
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getEvictions() {
        return evictions;
    }
}

public class Task3GenericCacheEngine {

    private static String pad(String text, int width) {
        while (text.length() < width) {
            text = text + " ";
        }
        return text;
    }

    private static String shortInfo(MediaAsset m) {
        if (m instanceof VideoClip) {
            VideoClip v = (VideoClip) m;
            return v.getResolution() + ", " + v.getDurationSec() + " сек, " + v.getSizeMb() + " МБ";
        }
        AudioTrack a = (AudioTrack) m;
        return a.getArtist() + ", " + a.getBitrateKbps() + " kbps, " + a.getSizeMb() + " МБ";
    }

    public static void main(String[] args) {
        System.out.println("================ УЗАГАЛЬНЕНИЙ LRU-КЕШ МЕДІАФАЙЛІВ (GENERICS + LINKEDHASHMAP) ================");
        LruCache<String, MediaAsset> mediaCache = new LruCache<>(3);

        System.out.println("[1. ПОЧАТКОВЕ НАПОВНЕННЯ КЕШУ (maxCapacity = 3, accessOrder = true)]:");
        mediaCache.put("VID-01", new VideoClip("VID-01", "Java Generics Lecture", 420.5, "1080p", 2700));
        mediaCache.put("AUD-01", new AudioTrack("AUD-01", "Lo-Fi Coding Beats", 18.4, 320, "SynthWave Studio"));
        mediaCache.put("VID-02", new VideoClip("VID-02", "Big-O Visualization", 315.0, "4K", 1450));
        System.out.println("  + Додано VID-01, AUD-01, VID-02");
        System.out.println("  Порядок ключів (від найстарішого LRU до найсвіжішого MRU): " + mediaCache.keySet());

        System.out.println();
        System.out.println("[2. ЗВЕРНЕННЯ ДО КЕШУ ТА АВТОМАТИЧНЕ LRU-ВИТІСНЕННЯ]:");

        MediaAsset a = mediaCache.fetch("VID-01");
        System.out.println("  ✅ [HIT]  fetch('VID-01') -> [" + a.getMediaType() + "] " + a.getTitle()
                + " (" + shortInfo(a) + ")");
        System.out.println("     Новий порядок (VID-01 перемістився в MRU): " + mediaCache.keySet());

        MediaAsset unknown = mediaCache.fetch("UNKNOWN");
        System.out.println("  ❌ [MISS] fetch('UNKNOWN') -> " + unknown + " (файл відсутній у кеші)");

        System.out.println("  + Додавання AUD-02 ('Tech Podcast Ep.14')...");
        mediaCache.put("AUD-02", new AudioTrack("AUD-02", "Tech Podcast Ep.14", 45.6, 192, "DevTalk UA"));
        System.out.println("     Новий порядок: " + mediaCache.keySet());

        MediaAsset b = mediaCache.fetch("VID-02");
        System.out.println("  ✅ [HIT]  fetch('VID-02') -> [" + b.getMediaType() + "] " + b.getTitle()
                + " (" + shortInfo(b) + ")");
        System.out.println("     Новий порядок (VID-02 перемістився в MRU): " + mediaCache.keySet());

        System.out.println("  + Додавання VID-03 ('Map Internals Deep Dive')...");
        mediaCache.put("VID-03", new VideoClip("VID-03", "Map Internals Deep Dive", 510.0, "1080p", 3120));
        System.out.println("     Новий порядок: " + mediaCache.keySet());

        System.out.println();
        System.out.println("[3. ФІНАЛЬНИЙ СТАН КЕШУ ТА ПОЛІМОРФНИЙ ЗВІТ]:");
        int number = 1;
        double totalSize = 0;
        for (MediaAsset m : mediaCache.values()) {
            System.out.println("  " + number + ". [" + m.getMediaType() + "] " + m.getAssetId() + " | "
                    + pad(m.getTitle(), 23) + " | " + pad(m.getPlaybackInfo(), 32) + " | " + m.getSizeMb() + " МБ");
            totalSize = totalSize + m.getSizeMb();
            number++;
        }
        totalSize = Math.round(totalSize * 10) / 10.0;
        System.out.println("  Загальний обсяг активного кешу: " + totalSize + " МБ (" + mediaCache.size() + " / 3 слотів)");
        double hitRate = Math.round(mediaCache.getHitRate() * 100) / 100.0;
        System.out.println("  Метрики продуктивності: Hits = " + mediaCache.getHits() + " | Misses = "
                + mediaCache.getMisses() + " | Hit Rate = " + hitRate + "% | Evictions = " + mediaCache.getEvictions());
        System.out.println("=============================================================================================");
    }
}