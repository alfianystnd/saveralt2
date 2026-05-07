package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class UserUnit extends WithingsStructure {
    private short type;
    private short unit;
    private byte unknown1 = 0;
    private byte unknown2 = 0;

    public UserUnit() {
    }

    public UserUnit(short type, short unit) {
        this.type = type;
        this.unit = unit;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 10;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.put(this.unknown1);
        buffer.put(this.unknown2);
        buffer.putShort(this.type);
        buffer.putShort(this.unit);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.USER_UNIT;
    }
}
