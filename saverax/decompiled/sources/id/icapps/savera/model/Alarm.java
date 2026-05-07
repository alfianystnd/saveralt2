package id.icapps.savera.model;

import java.io.Serializable;

/* loaded from: classes15.dex */
public interface Alarm extends Serializable {
    public static final byte ALARM_DAILY = Byte.MAX_VALUE;
    public static final byte ALARM_FRI = 16;
    public static final byte ALARM_MON = 1;
    public static final byte ALARM_ONCE = 0;
    public static final byte ALARM_SAT = 32;
    public static final byte ALARM_SUN = 64;
    public static final byte ALARM_THU = 8;
    public static final byte ALARM_TUE = 2;
    public static final byte ALARM_WED = 4;
    public static final String EXTRA_ALARM = "alarm";

    String getDescription();

    boolean getEnabled();

    int getHour();

    int getMinute();

    int getPosition();

    int getRepetition();

    boolean getRepetition(int i);

    boolean getSmartWakeup();

    Integer getSmartWakeupInterval();

    boolean getSnooze();

    String getTitle();

    boolean getUnused();

    boolean isRepetitive();
}
