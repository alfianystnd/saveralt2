package id.icapps.savera.model;

import java.util.ArrayList;

/* loaded from: classes15.dex */
public class CalendarEventSpec {
    public static final byte TYPE_SUNRISE = 1;
    public static final byte TYPE_SUNSET = 2;
    public static final byte TYPE_UNKNOWN = 0;
    public boolean allDay;
    public String calName;
    public int color;
    public String description;
    public int durationInSeconds;

    /* renamed from: id, reason: collision with root package name */
    public long f194id;
    public String location;
    public ArrayList<Long> reminders;
    public int timestamp;
    public String title;
    public byte type;
}
