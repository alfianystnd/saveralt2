package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class Cmd22Command extends BaseCommand {
    private byte op;
    private boolean setSuccess;
    private short unknown;

    public byte getOp() {
        return this.op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.op = op;
    }

    public short getUnknown() {
        return this.unknown;
    }

    public void setUnknown(short unknown) {
        this.unknown = unknown;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 34);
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
        if (paramsLength != 3) {
            throwUnexpectedLength();
        }
        this.unknown = params.getShort();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.op);
        if (this.op == 1) {
            params.putShort(this.unknown);
            return (byte) 34;
        }
        return (byte) 34;
    }
}
