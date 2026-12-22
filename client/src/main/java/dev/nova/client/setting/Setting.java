package dev.nova.client.setting;

/**
 * Tek bir ayar. Tip T: Boolean, Double (min/max'li) veya Integer (ARGB renk).
 * JSON'a Gson ile (de)serialize edilir (bkz. ConfigManager).
 */
public class Setting<T> {
    public final String key;
    public final String label;
    public final double min, max; // sadece Double ayarlari icin
    private final T def;
    private T value;

    private Setting(String key, String label, T def, double min, double max) {
        this.key = key; this.label = label; this.def = def; this.value = def;
        this.min = min; this.max = max;
    }

    public static Setting<Boolean> bool(String key, String label, boolean def) {
        return new Setting<>(key, label, def, 0, 0);
    }

    public static Setting<Double> number(String key, String label, double def, double min, double max) {
        return new Setting<>(key, label, def, min, max);
    }

    /** ARGB renk. */
    public static Setting<Integer> color(String key, String label, int argb) {
        return new Setting<>(key, label, argb, 0, 0);
    }

    public T get() { return value; }
    public T defaultValue() { return def; }
    public Class<?> type() { return def.getClass(); }

    @SuppressWarnings("unchecked")
    public void set(Object v) {
        if (v instanceof Double d && def instanceof Double) {
            this.value = (T) Double.valueOf(Math.max(min, Math.min(max, d)));
        } else {
            this.value = (T) v;
        }
    }

    public boolean isBool() { return def instanceof Boolean; }
    public boolean isNumber() { return def instanceof Double; }
    public boolean isColor() { return def instanceof Integer; }
}
