package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class SetLanguageCommand extends BaseCommand {
    private byte language;
    private boolean setSuccess;

    public byte getLanguage() {
        return this.language;
    }

    public void setLanguage(byte language) {
        this.language = language;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 33, 1);
        this.setSuccess = params.get() == 1;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.language);
        return (byte) 33;
    }
}
