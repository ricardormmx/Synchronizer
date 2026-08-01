package dev.ricardorm.synchronizer.objects;

import java.util.HashMap;

public class PlayerStats {

    private final HashMap<String, Integer> stats;
    private boolean dirty;

    public PlayerStats() {
        this(new HashMap<>());
    }

    public PlayerStats(HashMap<String, Integer> stats) {
        this.stats = stats;
        dirty = false;
    }

    public HashMap<String, Integer> getStats() {
        return stats;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public void setStat(String key, int value) {
        stats.put(key, value);
        setDirty(true);
    }

}
