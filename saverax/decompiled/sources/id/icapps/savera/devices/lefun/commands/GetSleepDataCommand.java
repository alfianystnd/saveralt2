package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetSleepDataCommand extends BaseCommand {
    public static final int SLEEP_TYPE_AWAKE = 1;
    public static final int SLEEP_TYPE_DEEP_SLEEP = 3;
    public static final int SLEEP_TYPE_LIGHT_SLEEP = 2;
    private short currentRecord;
    private byte day;
    private byte daysAgo;
    private byte hour;
    private byte minute;
    private byte month;
    private byte sleepType;
    private short totalRecords;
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

    public short getTotalRecords() {
        return this.totalRecords;
    }

    public short getCurrentRecord() {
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

    public byte getSleepType() {
        return this.sleepType;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 21, 11);
        this.daysAgo = params.get();
        this.totalRecords = params.getShort();
        this.currentRecord = params.getShort();
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.hour = params.get();
        this.minute = params.get();
        this.sleepType = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.daysAgo);
        return (byte) 21;
    }
}
