package id.icapps.savera.capabilities;

/* loaded from: classes4.dex */
public class GpsCapability {

    /* loaded from: classes4.dex */
    public enum Band {
        SINGLE_BAND,
        DUAL_BAND
    }

    /* loaded from: classes4.dex */
    public enum Combination {
        LOW_POWER_GPS,
        GPS,
        GPS_BDS,
        GPS_GLONASS,
        GPS_GALILEO,
        ALL_SATELLITES
    }

    /* loaded from: classes4.dex */
    public enum Preset {
        ACCURACY,
        BALANCED,
        POWER_SAVING,
        CUSTOM
    }

    /* loaded from: classes4.dex */
    public enum SatelliteSearch {
        SPEED_FIRST,
        ACCURACY_FIRST
    }
}
