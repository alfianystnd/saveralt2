package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class AlarmSettings extends WithingsStructure {
    private short dayOfMonth;
    private short dayOfWeek;
    private short hour;
    private short minute;
    private short month;
    private short smartWakeupMinutes;
    private short year;

    public short getHour() {
        return this.hour;
    }

    public void setHour(short hour) {
        this.hour = hour;
    }

    public short getMinute() {
        return this.minute;
    }

    public void setMinute(short minute) {
        this.minute = minute;
    }

    public short getDayOfWeek() {
        return this.dayOfWeek;
    }

    public void setDayOfWeek(short dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public short getDayOfMonth() {
        return this.dayOfMonth;
    }

    public void setDayOfMonth(short dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }

    public short getMonth() {
        return this.month;
    }

    public void setMonth(short month) {
        this.month = month;
    }

    public short getYear() {
        return this.year;
    }

    public void setYear(short year) {
        this.year = year;
    }

    public short getYetUnkown() {
        return this.smartWakeupMinutes;
    }

    public void setSmartWakeupMinutes(short smartWakeupMinutes) {
        this.smartWakeupMinutes = smartWakeupMinutes;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 11;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.put((byte) this.hour);
        buffer.put((byte) this.minute);
        buffer.put((byte) this.dayOfWeek);
        buffer.put((byte) this.dayOfMonth);
        buffer.put((byte) this.month);
        buffer.put((byte) this.year);
        buffer.put((byte) this.smartWakeupMinutes);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.ALARM;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public boolean withEndOfMessage() {
        return true;
    }
}
