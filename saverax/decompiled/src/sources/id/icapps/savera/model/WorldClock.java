package id.icapps.savera.model;

import java.io.Serializable;

/* loaded from: classes15.dex */
public interface WorldClock extends Serializable {
    public static final String EXTRA_WORLD_CLOCK = "world_clock";

    String getCode();

    Boolean getEnabled();

    String getLabel();

    String getTimeZoneId();

    String getWorldClockId();
}
