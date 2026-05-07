package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class WorkoutScreen extends WithingsStructure {
    public static final byte MODE_ELSE = 1;
    public static final byte MODE_PACE = 2;
    public static final byte MODE_SPEED = 3;

    /* renamed from: id, reason: collision with root package name */
    public int f218id;
    public String name;
    public byte yetunknown1 = 0;
    public byte mode = 2;
    public short yetunknown2 = 0;

    public void setId(int id2) {
        this.f218id = id2;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMode(byte mode) {
        this.mode = mode;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 317;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) ((this.name != null ? this.name.getBytes().length : 0) + 9 + 4);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer rawDataBuffer) {
        rawDataBuffer.putInt(this.f218id);
        rawDataBuffer.put(this.yetunknown1);
        addStringAsBytesWithLengthByte(rawDataBuffer, this.name);
        rawDataBuffer.put(this.mode);
        rawDataBuffer.putShort(this.yetunknown2);
    }
}
