package id.icapps.savera.service.devices.hplus;

import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.devices.hplus.HPlusDataRecord;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

/* loaded from: classes15.dex */
public class HPlusDataRecordSleep extends HPlusDataRecord {
    public int bedTimeEnd;
    public int bedTimeStart;
    public int deepSleepMinutes;
    public int enterSleepMinutes;
    public int lightSleepMinutes;
    public int remSleepMinutes;
    public int spindleMinutes;
    public int wakeupCount;
    public int wakeupMinutes;

    public HPlusDataRecordSleep(byte[] data) {
        super(data, 100);
        int year = ((data[2] & 255) * 256) + (data[1] & 255);
        int month = data[3] & 255;
        int day = data[4] & 255;
        year = year < 2000 ? year + 1900 : year;
        if (year < 2000 || month > 12 || day <= 0 || day > 31) {
            throw new IllegalArgumentException("Invalid record date: " + year + "-" + month + "-" + day);
        }
        this.enterSleepMinutes = ((data[6] & 255) * 256) + (data[5] & 255);
        this.spindleMinutes = ((data[8] & 255) * 256) + (data[7] & 255);
        this.deepSleepMinutes = ((data[10] & 255) * 256) + (data[9] & 255);
        this.remSleepMinutes = ((data[12] & 255) * 256) + (data[11] & 255);
        this.wakeupMinutes = ((data[14] & 255) * 256) + (data[13] & 255);
        this.wakeupCount = ((data[16] & 255) * 256) + (data[15] & 255);
        int hour = data[17] & 255;
        int minute = data[18] & 255;
        Calendar sleepStart = GregorianCalendar.getInstance();
        sleepStart.clear();
        sleepStart.set(1, year);
        sleepStart.set(2, month - 1);
        sleepStart.set(5, day);
        sleepStart.set(11, hour);
        sleepStart.set(12, minute);
        sleepStart.set(13, 0);
        sleepStart.set(14, 0);
        this.bedTimeStart = (int) (sleepStart.getTimeInMillis() / 1000);
        this.bedTimeEnd = ((this.enterSleepMinutes + this.spindleMinutes + this.deepSleepMinutes + this.remSleepMinutes + this.wakeupMinutes) * 60) + this.bedTimeStart;
        this.lightSleepMinutes = this.enterSleepMinutes + this.spindleMinutes + this.remSleepMinutes;
        this.timestamp = this.bedTimeStart;
    }

    public List<HPlusDataRecord.RecordInterval> getIntervals() {
        List<HPlusDataRecord.RecordInterval> intervals = new ArrayList<>();
        int ts = this.bedTimeStart + (this.lightSleepMinutes * 60);
        intervals.add(new HPlusDataRecord.RecordInterval(this.bedTimeStart, ts, ActivityKind.LIGHT_SLEEP));
        intervals.add(new HPlusDataRecord.RecordInterval(ts, this.bedTimeEnd, ActivityKind.DEEP_SLEEP));
        return intervals;
    }

    public String toString() {
        Calendar s = GregorianCalendar.getInstance();
        s.setTimeInMillis(this.bedTimeStart * 1000);
        Calendar end = GregorianCalendar.getInstance();
        end.setTimeInMillis(this.bedTimeEnd * 1000);
        return String.format(Locale.US, "Sleep start: %s end: %s enter: %d spindles: %d rem: %d deep: %d wake: %d-%d", s.getTime(), end.getTime(), Integer.valueOf(this.enterSleepMinutes), Integer.valueOf(this.spindleMinutes), Integer.valueOf(this.remSleepMinutes), Integer.valueOf(this.deepSleepMinutes), Integer.valueOf(this.wakeupMinutes), Integer.valueOf(this.wakeupCount));
    }
}
