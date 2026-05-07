package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class RequestBondingCommand extends BaseCommand {
    public static final byte STATUS_ALREADY_BONDED = 0;
    public static final byte STATUS_BONDING_SUCCESSFUL = 1;
    private byte status;

    public byte getStatus() {
        return this.status;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 1, 1);
        this.status = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        return (byte) 1;
    }
}
