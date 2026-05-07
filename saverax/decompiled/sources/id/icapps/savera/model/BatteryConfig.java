package id.icapps.savera.model;

import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class BatteryConfig {
    private final int batteryIcon;
    private final int batteryIndex;
    private final int batteryLabel;
    private final int defaultFullThreshold;
    private final int defaultLowThreshold;

    public BatteryConfig(int batteryIndex) {
        this(batteryIndex, -1, -1);
    }

    public BatteryConfig(int batteryIndex, int batteryIcon, int batteryLabel) {
        this(batteryIndex, batteryIcon, batteryLabel, 10, 100);
    }

    public BatteryConfig(int batteryIndex, int batteryIcon, int batteryLabel, int defaultLowThreshold, int defaultFullThreshold) {
        this.batteryIndex = batteryIndex;
        this.batteryIcon = batteryIcon;
        this.batteryLabel = batteryLabel;
        this.defaultLowThreshold = defaultLowThreshold;
        this.defaultFullThreshold = defaultFullThreshold;
    }

    public int getBatteryIndex() {
        return this.batteryIndex;
    }

    public int getBatteryIcon() {
        return this.batteryIcon;
    }

    public int getBatteryLabel() {
        return this.batteryLabel;
    }

    public int getDefaultLowThreshold() {
        return this.defaultLowThreshold;
    }

    public int getDefaultFullThreshold() {
        return this.defaultFullThreshold;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BatteryConfig)) {
            return false;
        }
        BatteryConfig that = (BatteryConfig) o;
        return getBatteryIndex() == that.getBatteryIndex() && getBatteryIcon() == that.getBatteryIcon() && getBatteryLabel() == that.getBatteryLabel() && getDefaultLowThreshold() == that.getDefaultLowThreshold() && getDefaultFullThreshold() == that.getDefaultFullThreshold();
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(getBatteryIndex()), Integer.valueOf(getBatteryIcon()), Integer.valueOf(getBatteryLabel()), Integer.valueOf(getDefaultLowThreshold()), Integer.valueOf(getDefaultFullThreshold()));
    }
}
