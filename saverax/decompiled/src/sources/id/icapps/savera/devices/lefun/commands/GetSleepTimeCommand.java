package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetSleepTimeCommand extends BaseCommand {
    private byte day;
    private byte daysAgo;
    private short minutes;
    private byte month;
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

    public byte getYear() {
        return this.year;
    }

    public byte getMonth() {
        return this.month;
    }

    public byte getDay() {
        return this.day;
    }

    public short getMinutes() {
        return this.minutes;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 20, 6);
        this.daysAgo = params.get();
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.minutes = params.getShort();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.daysAgo);
        return (byte) 20;
    }
}
