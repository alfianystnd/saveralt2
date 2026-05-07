package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class SetRemoteCameraCommand extends BaseCommand {
    private boolean remoteCameraEnabled;
    private boolean setSuccess;

    public boolean getRemoteCameraEnabled() {
        return this.remoteCameraEnabled;
    }

    public void setRemoteCameraEnabled(boolean remoteCameraEnabled) {
        this.remoteCameraEnabled = remoteCameraEnabled;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 13, 1);
        this.setSuccess = params.get() == 1;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer byteBuffer) {
        byteBuffer.put(this.remoteCameraEnabled ? (byte) 1 : (byte) 0);
        return (byte) 13;
    }
}
