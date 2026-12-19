package com.bombamod;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Trzyma stan graczy oznaczonych komendą /bomba.
 * Wszystko tutaj jest czysto LOKALNE (kliencie) - nic nie jest wysyłane
 * do serwera ani do innych graczy. Nikt poza Tobą nie widzi licznika,
 * i nikt poza Tobą nie "traci" widoczności danego gracza - on normalnie
 * gra dalej, widziany przez wszystkich innych.
 */
public final class BombaManager {

    private BombaManager() {
    }

    public static final int TOTAL_SECONDS = 60;
    public static final int DEFAULT_HIDE_AFTER_SECONDS = 15;

    public static final class Entry {
        public final UUID uuid;
        public final String name;
        public final long startMillis;
        public final int hideAfterSeconds;
        public volatile boolean hidden;

        Entry(UUID uuid, String name, int hideAfterSeconds) {
            this.uuid = uuid;
            this.name = name;
            this.startMillis = System.currentTimeMillis();
            this.hideAfterSeconds = hideAfterSeconds;
            this.hidden = false;
        }

        public long elapsedSeconds() {
            return (System.currentTimeMillis() - startMillis) / 1000L;
        }

        public int secondsLeft() {
            long left = TOTAL_SECONDS - elapsedSeconds();
            return (int) Math.max(0, left);
        }
    }

    private static final Map<UUID, Entry> ACTIVE = new ConcurrentHashMap<>();

    /** Startuje licznik dla gracza. hideAfterSeconds musi być w zakresie 1..60. */
    public static void start(UUID uuid, String name, int hideAfterSeconds) {
        int clamped = Math.max(1, Math.min(TOTAL_SECONDS, hideAfterSeconds));
        ACTIVE.put(uuid, new Entry(uuid, name, clamped));
    }

    /** Usuwa oznaczenie - gracz natychmiast wraca do normalnego, widocznego stanu. */
    public static boolean cancel(UUID uuid) {
        return ACTIVE.remove(uuid) != null;
    }

    public static boolean isHidden(UUID uuid) {
        Entry e = ACTIVE.get(uuid);
        return e != null && e.hidden;
    }

    public static Entry get(UUID uuid) {
        return ACTIVE.get(uuid);
    }

    public static Collection<Entry> getActive() {
        return ACTIVE.values();
    }

    /** Wołane raz na tick klienta - uaktualnia, czy czas na ukrycie już minął. */
    public static void tick() {
        for (Entry e : ACTIVE.values()) {
            if (!e.hidden && e.elapsedSeconds() >= e.hideAfterSeconds) {
                e.hidden = true;
            }
        }
    }
}
