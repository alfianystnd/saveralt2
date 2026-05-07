package net.e175.klaus.solarpositioning;

import ch.qos.logback.core.CoreConstants;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public final class AzimuthZenithAngle {
    private final double azimuth;
    private final double zenithAngle;

    public AzimuthZenithAngle(final double azimuth, final double zenithAngle) {
        this.zenithAngle = zenithAngle;
        this.azimuth = azimuth;
    }

    public double getZenithAngle() {
        return this.zenithAngle;
    }

    public double getAzimuth() {
        return this.azimuth;
    }

    public String toString() {
        return "AzimuthZenithAngle{" + String.format("azimuth=%.6f°", Double.valueOf(this.azimuth)) + String.format(", zenithAngle=%.6f°", Double.valueOf(this.zenithAngle)) + CoreConstants.CURLY_RIGHT;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        AzimuthZenithAngle that = (AzimuthZenithAngle) o;
        return Double.compare(that.azimuth, this.azimuth) == 0 && Double.compare(that.zenithAngle, this.zenithAngle) == 0;
    }

    public int hashCode() {
        return Objects.hash(Double.valueOf(this.azimuth), Double.valueOf(this.zenithAngle));
    }
}
