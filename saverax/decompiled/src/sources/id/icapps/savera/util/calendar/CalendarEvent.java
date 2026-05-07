package id.icapps.savera.util.calendar;

import j$.util.Objects;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public class CalendarEvent {
    private final boolean allDay;
    private final long begin;
    private final String calAccountName;
    private final String calAccountType;
    private final String calName;
    private final String calendarId;
    private final int color;
    private final String description;
    private final long end;

    /* renamed from: id, reason: collision with root package name */
    private final long f220id;
    private final String location;
    private final String organizer;
    private List<Long> remindersAbsoluteTs = new ArrayList();
    private final String rrule;
    private final String title;

    public CalendarEvent(long begin, long end, long id2, String title, String description, String location, String calName, String calAccountName, int color, boolean allDay, String organizer, String calAccountType, String calendarId, String rrule) {
        this.begin = begin;
        this.end = end;
        this.f220id = id2;
        this.title = title;
        this.description = description;
        this.location = location;
        this.calName = calName;
        this.calAccountName = calAccountName;
        this.color = color;
        this.allDay = allDay;
        this.organizer = organizer;
        this.calAccountType = calAccountType;
        this.calendarId = calendarId;
        this.rrule = rrule;
    }

    public List<Long> getRemindersAbsoluteTs() {
        return this.remindersAbsoluteTs;
    }

    public void setRemindersAbsoluteTs(List<Long> remindersAbsoluteTs) {
        this.remindersAbsoluteTs = remindersAbsoluteTs;
    }

    public long getBegin() {
        return this.begin;
    }

    public int getBeginSeconds() {
        return (int) (this.begin / 1000);
    }

    public long getEnd() {
        return this.end;
    }

    public int getEndSeconds() {
        return (int) (this.end / 1000);
    }

    public long getDuration() {
        return this.end - this.begin;
    }

    public int getDurationSeconds() {
        return (int) (getDuration() / 1000);
    }

    public short getDurationMinutes() {
        return (short) (getDurationSeconds() / 60);
    }

    public long getId() {
        return this.f220id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getOrganizer() {
        return this.organizer;
    }

    public String getDescription() {
        return this.description;
    }

    public String getLocation() {
        return this.location;
    }

    public String getCalName() {
        return this.calName;
    }

    public String getCalAccountName() {
        return this.calAccountName;
    }

    public String getUniqueCalName() {
        return getCalAccountName() + '/' + getCalName();
    }

    public int getColor() {
        return this.color;
    }

    public boolean isAllDay() {
        return this.allDay;
    }

    public String getCalAccountType() {
        return this.calAccountType;
    }

    public String getCalendarId() {
        return this.calendarId;
    }

    public String getRrule() {
        return this.rrule;
    }

    public boolean equals(Object other) {
        if (!(other instanceof CalendarEvent)) {
            return false;
        }
        CalendarEvent e = (CalendarEvent) other;
        return getId() == e.getId() && Objects.equals(getTitle(), e.getTitle()) && getBegin() == e.getBegin() && Objects.equals(getLocation(), e.getLocation()) && Objects.equals(getDescription(), e.getDescription()) && getEnd() == e.getEnd() && Objects.equals(getCalName(), e.getCalName()) && Objects.equals(getCalAccountName(), e.getCalAccountName()) && getColor() == e.getColor() && isAllDay() == e.isAllDay() && Objects.equals(getOrganizer(), e.getOrganizer()) && Objects.equals(getRemindersAbsoluteTs(), e.getRemindersAbsoluteTs()) && Objects.equals(getCalAccountType(), e.getCalAccountType()) && Objects.equals(getCalendarId(), e.getCalendarId()) && Objects.equals(getRrule(), e.getRrule());
    }

    public int hashCode() {
        int result = (int) this.f220id;
        return (((((((((((((((((((((((((((result * 31) + Objects.hash(this.title)) * 31) + Long.valueOf(this.begin).hashCode()) * 31) + Objects.hash(this.location)) * 31) + Objects.hash(this.description)) * 31) + Long.valueOf(this.end).hashCode()) * 31) + Objects.hash(this.calName)) * 31) + Objects.hash(this.calAccountName)) * 31) + Integer.valueOf(this.color).hashCode()) * 31) + Boolean.valueOf(this.allDay).hashCode()) * 31) + Objects.hash(this.organizer)) * 31) + Objects.hash(this.remindersAbsoluteTs)) * 31) + Objects.hash(this.calAccountType)) * 31) + Objects.hash(this.calendarId)) * 31) + Objects.hash(this.rrule);
    }
}
