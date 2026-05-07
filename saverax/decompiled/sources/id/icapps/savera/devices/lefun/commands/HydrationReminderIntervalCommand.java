package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class HydrationReminderIntervalCommand extends BaseCommand {
    private byte hydrationReminderInterval;

    /* renamed from: op */
    private byte f563op;
    private boolean setSuccess;

    public byte getOp() {
        return this.f563op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f563op = op;
    }

    public byte getHydrationReminderInterval() {
        return this.hydrationReminderInterval;
    }

    public void setHydrationReminderInterval(byte hydrationReminderInterval) {
        if (hydrationReminderInterval == 0) {
            throw new IllegalArgumentException("Interval must be non-zero");
        }
        this.hydrationReminderInterval = hydrationReminderInterval;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 12);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f563op = params.get();
        if (this.f563op != 0) {
            if (this.f563op == 1) {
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
        this.hydrationReminderInterval = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f563op);
        if (this.f563op == 1) {
            params.put(this.hydrationReminderInterval);
            return (byte) 12;
        }
        return (byte) 12;
    }
}
