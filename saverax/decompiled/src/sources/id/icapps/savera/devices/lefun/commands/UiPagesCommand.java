package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class UiPagesCommand extends BaseCommand {
    private byte op;
    private short pages;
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

    public boolean getPage(int index) {
        if (index < 0 || index >= 16) {
            throw new IllegalArgumentException("Index must be between 0 and 15 inclusive");
        }
        return getBit(this.pages, 1 << index);
    }

    public void setPage(int index, boolean enabled) {
        if (index < 0 || index >= 16) {
            throw new IllegalArgumentException("Index must be between 0 and 15 inclusive");
        }
        this.pages = setBit(this.pages, 1 << index, enabled);
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 7);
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
        this.pages = params.getShort();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.op);
        if (this.op == 1) {
            params.putShort(this.pages);
            return (byte) 7;
        }
        return (byte) 7;
    }
}
