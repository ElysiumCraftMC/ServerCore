package me.wesley1808.servercore.common.dynamic;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * An entry of the setting order, which can be limited to a part of the range of its dynamic setting.
 * This allows the same setting to be used multiple times with different ranges.
 */
public class LinkedSetting {
    private final DynamicSetting setting;
    private final Double min;
    private final Double max;
    private LinkedSetting prev;
    private LinkedSetting next;

    private LinkedSetting(DynamicSetting setting, Double min, Double max) {
        this.setting = setting;
        this.min = min;
        this.max = max;
    }

    /**
     * Parses entries like "view_distance" and "view_distance:5-10".
     *
     * @throws IllegalArgumentException when the entry is invalid.
     */
    public static LinkedSetting parse(String entry) {
        String[] parts = entry.split(":", 2);
        DynamicSetting setting = DynamicSetting.valueOf(parts[0].trim().toUpperCase(Locale.ENGLISH));
        if (parts.length == 1) {
            return new LinkedSetting(setting, null, null);
        }

        String[] range = parts[1].split("-", 2);
        if (range.length != 2) {
            throw new IllegalArgumentException("Expected a range like 5-10: " + entry);
        }

        double min = Double.parseDouble(range[0].trim());
        double max = Double.parseDouble(range[1].trim());
        if (!(min >= setting.getLowerBound() && max >= min && max <= setting.getUpperBound())) {
            throw new IllegalArgumentException("Invalid range: " + entry);
        }

        return new LinkedSetting(setting, min, max);
    }

    public void link(LinkedSetting prev, LinkedSetting next) {
        this.prev = prev;
        this.next = next;
    }

    public DynamicSetting getSetting() {
        return this.setting;
    }

    public double getMin() {
        return this.min != null ? this.min : this.setting.getConfiguredMin();
    }

    public double getMax() {
        return this.max != null ? this.max : this.setting.getConfiguredMax();
    }

    public boolean modify(boolean increase, DynamicManager manager) {
        BigDecimal value = this.newValue(increase);
        if (this.shouldModify(value)) {
            this.setting.set(value, manager);
            return true;
        }
        return false;
    }

    private boolean shouldModify(BigDecimal value) {
        int compared = value.compareTo(this.setting.getValue());
        return compared != 0
               && (compared < 0 || (!this.isMaximum() && (this.next == null || this.next.isMaximum())))
               && (compared > 0 || (!this.isMinimum() && (this.prev == null || this.prev.isMinimum())));
    }

    private BigDecimal newValue(boolean increase) {
        BigDecimal increment = BigDecimal.valueOf(this.setting.getIncrement());
        return increase
                ? this.setting.getValue().add(increment).min(BigDecimal.valueOf(this.getMax()))
                : this.setting.getValue().subtract(increment).max(BigDecimal.valueOf(this.getMin()));
    }

    private boolean isMinimum() {
        return this.setting.get() <= this.getMin();
    }

    private boolean isMaximum() {
        return this.setting.get() >= this.getMax();
    }
}
