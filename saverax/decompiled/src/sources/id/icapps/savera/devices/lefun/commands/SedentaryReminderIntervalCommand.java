package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class SedentaryReminderIntervalCommand extends BaseCommand {
    private byte op;
    private byte sedentaryReminderInterval;
    private boolean setSuccess;

    public byte getOp() {
        return this.op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.op = op;
    }

    public byte getSedentaryReminderInterval() {
        return this.sedentaryReminderInterval;
    }

    public void setSedentaryReminderInterval(byte sedentaryReminderInterval) {
        if (sedentaryReminderInterval == 0) {
            throw new IllegalArgumentException("Interval must be non-zero");
        }
        this.sedentaryReminderInterval = sedentaryReminderInterval;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 11);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.op = params.get();
        if (this.op != 0) {
            if (this.op == 1) {
                if (paramsLength != 2) {
                    throwUnexpectedLength();
                }
                this.setSuccess = params.get() == 1;
                return;
            }
            throw new IllegalArgumentException("Invalid operation type received");
        }
        if (paramsLength != 2) {
            throwUnexpectedLength();
        }
        this.sedentaryReminderInterval = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.op);
        if (this.op == 1) {
            params.put(this.sedentaryReminderInterval);
            return (byte) 11;
        }
        return (byte) 11;
    }
}
