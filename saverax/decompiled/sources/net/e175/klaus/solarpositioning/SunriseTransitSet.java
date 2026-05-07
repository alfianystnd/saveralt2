package net.e175.klaus.solarpositioning;

import ch.qos.logback.core.CoreConstants;
import p010j$.time.ZonedDateTime;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public final class SunriseTransitSet {
    private final ZonedDateTime sunrise;
    private final ZonedDateTime sunset;
    private final ZonedDateTime transit;
    private final Type type;

    /* loaded from: classes19.dex */
    public enum Type {
        NORMAL,
        ALL_DAY,
        ALL_NIGHT
    }

    public SunriseTransitSet(Type type, ZonedDateTime sunrise, ZonedDateTime transit, ZonedDateTime sunset) {
        this.type = type;
        this.sunrise = sunrise;
        this.transit = transit;
        this.sunset = sunset;
    }

    public Type getType() {
        return this.type;
    }

    public ZonedDateTime getSunrise() {
        return this.sunrise;
    }

    public ZonedDateTime getTransit() {
        return this.transit;
    }

    public ZonedDateTime getSunset() {
        return this.sunset;
    }

    public String toString() {
        return "SunriseTransitSet{type=" + this.type + ", sunrise=" + this.sunrise + ", transit=" + this.transit + ", sunset=" + this.sunset + CoreConstants.CURLY_RIGHT;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SunriseTransitSet that = (SunriseTransitSet) o;
        return this.type == that.type && Objects.equals(this.sunrise, that.sunrise) && this.transit.equals(that.transit) && Objects.equals(this.sunset, that.sunset);
    }

    public int hashCode() {
        return Objects.hash(this.type, this.sunrise, this.transit, this.sunset);
    }
}
