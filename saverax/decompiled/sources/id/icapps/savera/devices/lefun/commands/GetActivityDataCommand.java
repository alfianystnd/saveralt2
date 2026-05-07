package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetActivityDataCommand extends BaseCommand {
    private short calories;
    private byte currentRecord;
    private byte day;
    private byte daysAgo;
    private short distance;
    private byte hour;
    private byte minute;
    private byte month;
    private short steps;
    private byte totalRecords;
    private byte year;

    public byte getDaysAgo() {
        return this.daysAgo;
    }

    public void setDaysAgo(byte daysAgo) {
        if (daysAgo < 0 || daysAgo > 6) {
            throw new IllegalArgumentException("Days ago must be between 0 and 6 inclusive");
        }
        this.daysAgo = daysAgo;
    }

    public byte getTotalRecords() {
        return this.totalRecords;
    }

    public byte getCurrentRecord() {
        return this.currentRecord;
    }

    public byte getYear() {
        return this.year;
    }

    public byte getMonth() {
        return this.month;
    }

    public byte getDay() {
        return this.day;
    }

    public byte getHour() {
        return this.hour;
    }

    public byte getMinute() {
        return this.minute;
    }

    public short getSteps() {
        return this.steps;
    }

    public short getDistance() {
        return this.distance;
    }

    public short getCalories() {
        return this.calories;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 19, 14);
        this.daysAgo = params.get();
        this.totalRecords = params.get();
        this.currentRecord = params.get();
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.hour = params.get();
        this.minute = params.get();
        this.steps = params.getShort();
        this.distance = params.getShort();
        this.calories = params.getShort();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.daysAgo);
        return (byte) 19;
    }
}
