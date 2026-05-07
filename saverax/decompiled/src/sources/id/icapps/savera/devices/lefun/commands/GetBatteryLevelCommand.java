package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetBatteryLevelCommand extends BaseCommand {
    private byte batteryLevel;

    public byte getBatteryLevel() {
        return this.batteryLevel;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 3, 1);
        this.batteryLevel = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        return (byte) 3;
    }
}
