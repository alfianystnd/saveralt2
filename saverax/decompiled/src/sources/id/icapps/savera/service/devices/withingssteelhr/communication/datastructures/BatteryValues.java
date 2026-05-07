package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class BatteryValues extends WithingsStructure {
    private short percent;
    private short status;
    private int volt;

    public short getPercent() {
        return this.percent;
    }

    public void setPercent(short percent) {
        this.percent = percent;
    }

    public short getStatus() {
        return this.status;
    }

    public void setStatus(short status) {
        this.status = status;
    }

    public int getVolt() {
        return this.volt;
    }

    public void setVolt(int volt) {
        this.volt = volt;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 14;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.percent = (short) (rawDataBuffer.get() & 255);
        this.status = (short) (rawDataBuffer.get() & 255);
        this.volt = rawDataBuffer.getInt();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 1284;
    }
}
