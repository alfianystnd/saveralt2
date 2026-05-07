package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class WorkoutScreenData extends WithingsStructure {
    public short faceMode;
    public int flag;

    /* renamed from: id, reason: collision with root package name */
    public long f219id;
    public String name;
    public short version;

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) ((this.name != null ? this.name.getBytes().length : 0) + 13);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.f219id = rawDataBuffer.getInt() & 4294967295L;
        this.version = (short) (rawDataBuffer.get() & 255);
        this.name = getNextString(rawDataBuffer);
        this.faceMode = (short) (rawDataBuffer.get() & 255);
        this.flag = rawDataBuffer.getShort() & 65535;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 317;
    }
}
