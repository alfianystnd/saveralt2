package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class FeaturesCommand extends BaseCommand {
    public static final int FEATURE_ANTI_LOST = 5;
    public static final int FEATURE_HYDRATION_REMINDER = 2;
    public static final int FEATURE_RAISE_TO_WAKE = 0;
    public static final int FEATURE_REMOTE_CAMERA = 3;
    public static final int FEATURE_SEDENTARY_REMINDER = 1;
    public static final int FEATURE_UNKNOWN_4 = 4;
    private short features;

    /* renamed from: op */
    private byte f562op;
    private boolean setSuccess;

    public byte getOp() {
        return this.f562op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f562op = op;
    }

    public boolean getFeature(int index) {
        if (index < 0 || index > 5) {
            throw new IllegalArgumentException("Index must be between 0 and 5 inclusive");
        }
        return getBit(this.features, 1 << index);
    }

    public void setFeature(int index, boolean enabled) {
        if (index < 0 || index > 5) {
            throw new IllegalArgumentException("Index must be between 0 and 5 inclusive");
        }
        this.features = setBit(this.features, 1 << index, enabled);
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 8);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f562op = params.get();
        if (this.f562op != 0) {
            if (this.f562op == 1) {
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
        this.features = params.getShort();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f562op);
        if (this.f562op == 1) {
            params.putShort(this.features);
            return (byte) 8;
        }
        return (byte) 8;
    }
}
