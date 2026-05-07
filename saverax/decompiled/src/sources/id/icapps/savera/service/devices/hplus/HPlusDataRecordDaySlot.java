package id.icapps.savera.service.devices.hplus;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/* loaded from: classes15.dex */
public class HPlusDataRecordDaySlot extends HPlusDataRecord {
    private int age;
    public int heartRate;
    public int intensity;
    public int secondsInactive;
    public int slot;
    public int steps;

    public HPlusDataRecordDaySlot(byte[] data, int age) {
        super(data, 102);
        this.steps = -1;
        this.secondsInactive = -1;
        this.heartRate = -1;
        this.age = 0;
        this.intensity = -1;
        int a = ((data[4] & 255) * 256) + (data[5] & 255);
        if (a >= 144) {
            throw new IllegalArgumentException("Invalid Slot Number");
        }
        this.slot = a;
        this.heartRate = data[1] & 255;
        if (this.heartRate == 255 || this.heartRate == 0) {
            this.heartRate = -1;
        }
        this.steps = ((data[2] & 255) * 256) + (data[3] & 255);
        this.secondsInactive = data[7] & 255;
        Calendar slotTime = GregorianCalendar.getInstance();
        slotTime.set(12, (this.slot % 6) * 10);
        slotTime.set(11, this.slot / 6);
        slotTime.set(13, 0);
        this.timestamp = (int) (slotTime.getTimeInMillis() / 1000);
        this.age = age;
        this.intensity = (int) ((this.heartRate * 100) / (208.0d - (age * 0.7d)));
    }

    public String toString() {
        Calendar slotTime = GregorianCalendar.getInstance();
        slotTime.setTimeInMillis(this.timestamp * 1000);
        return String.format(Locale.US, "Slot: %d, Time: %s, Steps: %d, InactiveSeconds: %d, HeartRate: %d", Integer.valueOf(this.slot), slotTime.getTime(), Integer.valueOf(this.steps), Integer.valueOf(this.secondsInactive), Integer.valueOf(this.heartRate));
    }

    public void accumulate(HPlusDataRecordDaySlot other) {
        if (other == null) {
            return;
        }
        if (this.steps == -1) {
            this.steps = other.steps;
        } else if (other.steps != -1) {
            this.steps += other.steps;
        }
        if (this.heartRate == -1) {
            this.heartRate = other.heartRate;
        } else if (other.heartRate != -1) {
            this.heartRate = (this.heartRate + other.heartRate) / 2;
        }
        this.secondsInactive += other.secondsInactive;
        this.intensity = (int) ((this.heartRate * 100) / (208.0d - (this.age * 0.7d)));
    }

    public boolean isValid() {
        return (this.steps == 0 && this.secondsInactive == 0 && this.heartRate == -1) ? false : true;
    }
}
