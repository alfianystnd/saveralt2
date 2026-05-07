package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class ScreenSettings extends WithingsStructure {

    /* renamed from: id, reason: collision with root package name */
    private int f217id;
    private byte idOnDevice;
    private int userId = 123456;
    private int yetUnknown1 = 0;
    private int yetUnknown2 = 0;
    private byte yetUnkown3 = 1;

    public int getId() {
        return this.f217id;
    }

    public void setId(int id2) {
        this.f217id = id2;
    }

    public byte getIdOnDevice() {
        return this.idOnDevice;
    }

    public void setIdOnDevice(byte idOnDevice) {
        this.idOnDevice = idOnDevice;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 22;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.putInt(this.f217id);
        buffer.putInt(this.userId);
        buffer.putInt(this.yetUnknown1);
        buffer.putInt(this.yetUnknown2);
        buffer.put(this.idOnDevice);
        buffer.put(this.yetUnkown3);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.SCREEN_SETTINGS;
    }
}
