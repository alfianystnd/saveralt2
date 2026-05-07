package id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm;

import org.apache.commons.lang3.StringUtils;

/* loaded from: classes16.dex */
public class Alarm {
    public final int WEEKDAY_FRIDAY;
    public final int WEEKDAY_MONDAY;
    public final int WEEKDAY_SATURDAY;
    public final int WEEKDAY_SUNDAY;
    public final int WEEKDAY_THURSDAY;
    public final int WEEKDAY_TUESDAY;
    public final int WEEKDAY_WEDNESDAY;
    private byte days;
    private final byte hour;
    private String message;
    private final byte minute;
    private final boolean repeat;
    private String title;

    public Alarm(byte minute, byte hour, String title, String message) {
        this.WEEKDAY_SUNDAY = 0;
        this.WEEKDAY_MONDAY = 1;
        this.WEEKDAY_TUESDAY = 2;
        this.WEEKDAY_THURSDAY = 3;
        this.WEEKDAY_WEDNESDAY = 4;
        this.WEEKDAY_FRIDAY = 5;
        this.WEEKDAY_SATURDAY = 6;
        this.days = (byte) 0;
        this.minute = minute;
        this.hour = hour;
        this.repeat = false;
        this.title = title;
        this.message = message;
    }

    public Alarm(byte minute, byte hour, byte days, String title, String message) {
        this.WEEKDAY_SUNDAY = 0;
        this.WEEKDAY_MONDAY = 1;
        this.WEEKDAY_TUESDAY = 2;
        this.WEEKDAY_THURSDAY = 3;
        this.WEEKDAY_WEDNESDAY = 4;
        this.WEEKDAY_FRIDAY = 5;
        this.WEEKDAY_SATURDAY = 6;
        this.days = (byte) 0;
        this.minute = minute;
        this.hour = hour;
        this.repeat = true;
        this.days = days;
        this.title = title;
        this.message = message;
    }

    public void setDayEnabled(int day, boolean enabled) {
        if (enabled) {
            this.days = (byte) ((1 << day) | this.days);
        } else {
            this.days = (byte) ((~(1 << day)) & this.days);
        }
    }

    public byte[] getData() {
        byte first = -1;
        if (this.repeat) {
            first = (byte) (this.days | 128);
        }
        byte second = this.minute;
        if (this.repeat) {
            second = (byte) (second | 128);
        }
        byte third = this.hour;
        return new byte[]{first, second, third};
    }

    public static Alarm fromBytes(byte[] bytes) {
        if (bytes.length != 3) {
            throw new RuntimeException("alarm bytes length must be 3");
        }
        byte days = bytes[0];
        byte minutes = (byte) (bytes[1] & Byte.MAX_VALUE);
        boolean repeat = (bytes[1] & 128) == 128;
        if (repeat) {
            return new Alarm(minutes, bytes[2], days, "some title", "i dunno this should't happen");
        }
        return new Alarm(minutes, bytes[2], "some title", "i dunno this should't happen");
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String toString() {
        StringBuilder description = new StringBuilder(((int) this.hour) + ":" + ((int) this.minute) + "  ");
        if (this.repeat) {
            String[] dayNames = {"sunday", "monday", "tuesday", "thursday", "wednesday", "friday", "saturday"};
            for (int i = 0; i <= 6; i++) {
                if ((this.days & (1 << i)) != 0) {
                    description.append(dayNames[i]).append(StringUtils.SPACE);
                }
            }
        } else {
            description.append("not repeating");
        }
        return description.toString();
    }
}
