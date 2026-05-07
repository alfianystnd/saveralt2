package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class StartPpgSensingCommand extends BaseCommand {
    private byte ppgType;
    private boolean setSuccess;

    public int getPpgType() {
        return getLowestSetBitIndex(this.ppgType);
    }

    public void setPpgType(int type) {
        if (type < 0 || type > 2) {
            throw new IllegalArgumentException("Invalid PPG type");
        }
        this.ppgType = (byte) (1 << type);
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 15, 2);
        this.ppgType = params.get();
        this.setSuccess = params.get() == 1;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.ppgType);
        return (byte) 15;
    }
}
