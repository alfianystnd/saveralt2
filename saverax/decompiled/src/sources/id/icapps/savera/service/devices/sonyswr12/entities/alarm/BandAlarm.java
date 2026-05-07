package id.icapps.savera.service.devices.sonyswr12.entities.alarm;

import id.icapps.savera.model.Alarm;

/* loaded from: classes11.dex */
public class BandAlarm {
    public int hour;
    public int index;
    public int interval;
    public int minute;
    public AlarmRepeat repeat;
    public AlarmState state;

    public static BandAlarm fromAppAlarm(Alarm alarm, int index, int interval) {
        if (!alarm.getEnabled()) {
            return null;
        }
        int ahsInterval = interval / 5;
        return new BandAlarm(AlarmState.IDLE, index, ahsInterval, alarm.getHour(), alarm.getMinute(), new AlarmRepeat(alarm));
    }

    public BandAlarm(AlarmState state, int index, int interval, int hour, int minute, AlarmRepeat repeat) {
        this.state = state;
        this.index = index;
        this.interval = interval;
        this.hour = hour;
        this.minute = minute;
        this.repeat = repeat;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BandAlarm bandAlarm = (BandAlarm) o;
        return this.index == bandAlarm.index && this.hour == bandAlarm.hour && this.interval == bandAlarm.interval && this.minute == bandAlarm.minute && this.repeat.equals(bandAlarm.repeat) && this.state == bandAlarm.state;
    }

    public int hashCode() {
        return (((((((((this.state.hashCode() * 31) + this.index) * 31) + this.interval) * 31) + this.hour) * 31) + this.minute) * 31) + this.repeat.hashCode();
    }
}
