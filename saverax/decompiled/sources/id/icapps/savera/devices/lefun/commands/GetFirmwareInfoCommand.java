package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/* loaded from: classes15.dex */
public class GetFirmwareInfoCommand extends BaseCommand {
    private short devTypeReserveCode;
    private short hardwareVersion;
    private short softwareVersion;
    private short supportCode;
    private String typeCode;
    private String vendorCode;

    public short getSupportCode() {
        return this.supportCode;
    }

    public short getDevTypeReserveCode() {
        return this.devTypeReserveCode;
    }

    public String getTypeCode() {
        return this.typeCode;
    }

    public short getHardwareVersion() {
        return this.hardwareVersion;
    }

    public short getSoftwareVersion() {
        return this.softwareVersion;
    }

    public String getVendorCode() {
        return this.vendorCode;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 0, 16);
        this.supportCode = (short) (params.get() | (params.get() << 8));
        this.devTypeReserveCode = params.getShort();
        byte[] typeCodeBytes = new byte[4];
        params.get(typeCodeBytes);
        this.typeCode = new String(typeCodeBytes, StandardCharsets.US_ASCII);
        this.hardwareVersion = params.getShort();
        this.softwareVersion = params.getShort();
        byte[] vendorCodeBytes = new byte[4];
        params.get(vendorCodeBytes);
        this.vendorCode = new String(vendorCodeBytes, StandardCharsets.US_ASCII);
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        return (byte) 0;
    }
}
