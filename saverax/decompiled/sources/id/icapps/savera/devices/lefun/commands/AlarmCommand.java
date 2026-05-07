package id.icapps.savera.devices.lefun.commands;

import id.icapps.savera.devices.lefun.LefunConstants;
import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class AlarmCommand extends BaseCommand {
    public static final int DOW_FRIDAY = 5;
    public static final int DOW_MONDAY = 1;
    public static final int DOW_SATURDAY = 6;
    public static final int DOW_SUNDAY = 0;
    public static final int DOW_THURSDAY = 4;
    public static final int DOW_TUESDAY = 2;
    public static final int DOW_WEDNESDAY = 3;
    private byte dayOfWeek;
    private boolean enabled;
    private byte hour;
    private byte index;
    private byte minute;
    private byte numOfSnoozes;

    /* renamed from: op */
    private byte f559op;
    private boolean setSuccess;
    private byte snoozeTime;

    public byte getOp() {
        return this.f559op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f559op = op;
    }

    public byte getIndex() {
        return this.index;
    }

    public void setIndex(byte index) {
        if (index < 0 || index >= LefunConstants.NUM_ALARM_SLOTS) {
            throw new IllegalArgumentException("Index must be between 0 and " + (LefunConstants.NUM_ALARM_SLOTS - 1) + " inclusive");
        }
        this.index = index;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public byte getNumOfSnoozes() {
        return this.numOfSnoozes;
    }

    public void setNumOfSnoozes(byte numOfSnoozes) {
        this.numOfSnoozes = numOfSnoozes;
    }

    public byte getSnoozeTime() {
        return this.snoozeTime;
    }

    public void setSnoozeTime(byte snoozeTime) {
        this.snoozeTime = snoozeTime;
    }

    public boolean getDayOfWeek(int day) {
        if (day < 0 || day > 6) {
            throw new IllegalArgumentException("Invalid day of week");
        }
        return getBit(this.dayOfWeek, 1 << day);
    }

    public void setDayOfWeek(int day, boolean enabled) {
        if (day < 0 || day > 6) {
            throw new IllegalArgumentException("Invalid day of week");
        }
        this.dayOfWeek = setBit(this.dayOfWeek, 1 << day, enabled);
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

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 5);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 2) {
            throwUnexpectedLength();
        }
        this.f559op = params.get();
        this.index = params.get();
        if (this.f559op == 0) {
            if (paramsLength != 8) {
                throwUnexpectedLength();
            }
            this.enabled = params.get() == 1;
            this.numOfSnoozes = params.get();
            this.snoozeTime = params.get();
            this.dayOfWeek = params.get();
            this.hour = params.get();
            this.minute = params.get();
            return;
        }
        if (this.f559op == 1) {
            if (paramsLength != 3) {
                throwUnexpectedLength();
            }
            this.setSuccess = params.get() == 1;
            return;
        }
        throw new IllegalArgumentException("Invalid operation type received");
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer byteBuffer) {
        byteBuffer.put(this.f559op);
        if (this.f559op == 1) {
            byteBuffer.put(this.index);
            byteBuffer.put(this.enabled ? (byte) 1 : (byte) 0);
            byteBuffer.put(this.numOfSnoozes);
            byteBuffer.put(this.snoozeTime);
            byteBuffer.put(this.dayOfWeek);
            byteBuffer.put(this.hour);
            byteBuffer.put(this.minute);
            return (byte) 5;
        }
        return (byte) 5;
    }
}
