package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class Cmd25Command extends BaseCommand {

    /* renamed from: op */
    private byte f561op;
    private boolean setSuccess;
    private int unknown;

    public byte getOp() {
        return this.f561op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f561op = op;
    }

    public int getUnknown() {
        return this.unknown;
    }

    public void setUnknown(int unknown) {
        if (unknown < 0 || unknown > 65000) {
            throw new IllegalArgumentException("Value must be between 0 and 65000 inclusive");
        }
        this.unknown = unknown;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 37);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f561op = params.get();
        if (this.f561op != 0) {
            if (this.f561op == 1) {
                if (paramsLength != 2) {
                    throwUnexpectedLength();
                }
                this.setSuccess = params.get() == 1;
                return;
            }
            throw new IllegalArgumentException("Invalid operation type received");
        }
        if (paramsLength != 5) {
            throwUnexpectedLength();
        }
        this.unknown = params.getInt();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f561op);
        if (this.f561op == 1) {
            params.putInt(this.unknown);
            return (byte) 37;
        }
        return (byte) 37;
    }
}
