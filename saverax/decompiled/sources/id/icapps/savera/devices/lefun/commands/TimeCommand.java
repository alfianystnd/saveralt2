package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class TimeCommand extends BaseCommand {
    private byte day;
    private byte hour;
    private byte minute;
    private byte month;

    /* renamed from: op */
    private byte f567op;
    private byte second;
    private boolean setSuccess;
    private byte year;

    public byte getOp() {
        if (this.f567op != 0 && this.f567op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        return this.f567op;
    }

    public void setOp(byte op) {
        this.f567op = op;
    }

    public byte getYear() {
        return this.year;
    }

    public void setYear(byte year) {
        this.year = year;
    }

    public byte getMonth() {
        return this.month;
    }

    public void setMonth(byte month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12 inclusive");
        }
        this.month = month;
    }

    public byte getDay() {
        return this.day;
    }

    public void setDay(byte day) {
        if (day < 1 || day > 31) {
            throw new IllegalArgumentException("Day must be between 1 and 31 inclusive");
        }
        this.day = day;
    }

    public byte getHour() {
        return this.hour;
    }

    public void setHour(byte hour) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("Hour must be between 0 and 23 inclusive");
        }
        this.hour = hour;
    }

    public byte getMinute() {
        return this.minute;
    }

    public void setMinute(byte minute) {
        if (minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Minute must be between 0 and 59 inclusive");
        }
        this.minute = minute;
    }

    public byte getSecond() {
        return this.second;
    }

    public void setSecond(byte second) {
        if (second < 0 || second > 59) {
            throw new IllegalArgumentException("Second must be between 0 and 59 inclusive");
        }
        this.second = second;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 4);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f567op = params.get();
        if (this.f567op != 0) {
            if (this.f567op == 1) {
                if (paramsLength != 2) {
                    throwUnexpectedLength();
                }
                this.setSuccess = params.get() == 1;
                return;
            }
            throw new IllegalArgumentException("Invalid operation type received");
        }
        if (paramsLength != 7) {
            throwUnexpectedLength();
        }
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.hour = params.get();
        this.minute = params.get();
        this.second = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f567op);
        if (this.f567op == 1) {
            params.put(this.year);
            params.put(this.month);
            params.put(this.day);
            params.put(this.hour);
            params.put(this.minute);
            params.put(this.second);
            return (byte) 4;
        }
        return (byte) 4;
    }
}
