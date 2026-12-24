package me.wesley1808.servercore.common.dynamic;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;

import static me.wesley1808.servercore.common.config.tables.DynamicConfig.*;

public enum DynamicSetting {
    VIEW_DISTANCE(
            2, 128,
            VIEW_DISTANCE_UPDATE_RATE::get,
            VIEW_DISTANCE_INCREMENT::get,
            MIN_VIEW_DISTANCE::get,
            MAX_VIEW_DISTANCE::get,
            (manager, value) -> manager.modifyViewDistance(value.intValue())
    ),

    SIMULATION_DISTANCE(
            1, 128,
            UPDATE_RATE::get,
            SIMULATION_DISTANCE_INCREMENT::get,
            MIN_SIMULATION_DISTANCE::get,
            MAX_SIMULATION_DISTANCE::get,
            (manager, value) -> manager.modifySimulationDistance(value.intValue())
    ),

    MOBCAP_MULTIPLIER(
            0.1, 10,
            UPDATE_RATE::get,
            MOBCAP_INCREMENT::get,
            MIN_MOBCAP::get,
            MAX_MOBCAP::get,
            (manager, value) -> DynamicManager.modifyMobcaps(value)
    ),

    CHUNK_TICK_DISTANCE(
            1, 128,
            UPDATE_RATE::get,
            CHUNK_TICK_DISTANCE_INCREMENT::get,
            MIN_CHUNK_TICK_DISTANCE::get,
            MAX_CHUNK_TICK_DISTANCE::get
    );

    private static final List<LinkedSetting> ORDER = new ObjectArrayList<>();
    private final double lowerBound;
    private final double upperBound;
    private final BiConsumer<DynamicManager, Double> onChanged;
    private final DoubleSupplier increment;
    private final DoubleSupplier min;
    private final DoubleSupplier max;
    private final IntSupplier interval;
    private BigDecimal value;
    private double cachedValue;

    DynamicSetting(double lowerBound, double upperBound, IntSupplier interval, DoubleSupplier increment, DoubleSupplier min, DoubleSupplier max) {
        this(lowerBound, upperBound, interval, increment, min, max, null);
    }

    DynamicSetting(double lowerBound, double upperBound, IntSupplier interval, DoubleSupplier increment, DoubleSupplier min, DoubleSupplier max, BiConsumer<DynamicManager, Double> onChanged) {
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.interval = interval;
        this.onChanged = onChanged;
        this.increment = increment;
        this.min = min;
        this.max = max;
        this.reset();
    }

    public static void loadCustomOrder() {
        ORDER.clear();
        for (String entry : SETTING_ORDER.get()) {
            ORDER.add(LinkedSetting.parse(entry));
        }

        for (int i = 0; i < ORDER.size(); i++) {
            LinkedSetting prev = i == 0 ? null : ORDER.get(i - 1);
            LinkedSetting next = i == ORDER.size() - 1 ? null : ORDER.get(i + 1);
            ORDER.get(i).link(prev, next);
        }
    }

    /**
     * Decreases the first or increases the last setting of the order that can still be modified.
     */
    public static void modifyNext(boolean increase, int count, DynamicManager manager) {
        for (LinkedSetting linked : increase ? Lists.reverse(ORDER) : ORDER) {
            if (linked.getSetting().shouldRun(count) && linked.modify(increase, manager)) {
                break;
            }
        }
    }

    public static void resetAll() {
        for (DynamicSetting setting : values()) {
            setting.reset();
        }
    }

    public double get() {
        return this.cachedValue;
    }

    public boolean shouldRun(int count) {
        return count % this.interval.getAsInt() == 0;
    }

    public boolean isEnabled() {
        return ORDER.stream().anyMatch(linked -> linked.getSetting() == this);
    }

    /**
     * The highest value that the setting can dynamically be increased to.
     */
    public double getMaximum() {
        return ORDER.stream()
                .filter(linked -> linked.getSetting() == this)
                .mapToDouble(LinkedSetting::getMax)
                .max()
                .orElseGet(this.max);
    }

    public BigDecimal getValue() {
        return this.value;
    }

    public double getIncrement() {
        return this.increment.getAsDouble();
    }

    public double getConfiguredMin() {
        return this.min.getAsDouble();
    }

    public double getConfiguredMax() {
        return this.max.getAsDouble();
    }

    public double getLowerBound() {
        return this.lowerBound;
    }

    public double getUpperBound() {
        return this.upperBound;
    }

    public void reset() {
        this.set(this.max.getAsDouble(), null);
    }

    public void set(double value, @Nullable DynamicManager manager) {
        this.set(BigDecimal.valueOf(value), manager);
    }

    public void set(BigDecimal value, @Nullable DynamicManager manager) {
        this.value = value;
        this.cachedValue = value.doubleValue();

        if (this.onChanged != null && manager != null) {
            this.onChanged.accept(manager, this.cachedValue);
        }
    }
}
